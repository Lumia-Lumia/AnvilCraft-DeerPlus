package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.recipe.data.RingComponentUpgradeData;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import dev.anvilcraft.lib.v2.util.predicate.ChanceItemStack;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.StampingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 秋枫三环刀 → 五环刀的物品冲压升级配方。
 *
 * <p>使用 AnvilCraft 的冲压平台（铁砧砸下），输入三环刀 + 2 个金属粒，
 * 生成五环刀并合并词条。</p>
 *
 * <p>必须继承 {@link StampingRecipe} 而非直接继承 {@code AbstractProcessRecipe}：
 * AnvilCraft 的 JEI {@code StampingCategory} 会把配方强制转换为 {@link StampingRecipe}，
 * 若本类不是其子类，JEI 显示冲压配方时会抛 {@link ClassCastException}。</p>
 */
public class AutumniumStampingRecipe extends StampingRecipe {
    /**
     * 1.6 冲压台从台底输出产物：context.pos 位于冲压台顶面，-1.0 即落到冲压台底部
     * （与 ItemStampingBehavior 的 pos.below().getCenter() + 0.5 对齐）。
     */
    private static final Vec3 OUTPUT_OFFSET = new Vec3(0.0, -1.0, 0.0);

    private final Item target;

    public AutumniumStampingRecipe(
        List<ItemIngredientPredicate> itemIngredients, List<ChanceItemStack> results, Item target
    ) {
        // 不把 results 放入 Property（resultItems 会被 AbstractProcessRecipe 自动生成 SpawnItem 白板输出）：
        // 输出由 AutumniumAffixMergeOutcome 生成带词条的新刀；JEI 展示用 getResultItems() 返回 target
        super(itemIngredients, List.of());
        this.target = target;
        this.getProperty().setItemOutputOffset(OUTPUT_OFFSET);
        this.getProperty().addOutcome(new AutumniumAffixMergeOutcome(OUTPUT_OFFSET, target));
    }

    @Override
    public boolean matches(InWorldRecipeContext context, Level level) {
        // 一次只能加工一把：输入区域必须恰好有一把大环刀，多把时不匹配（不进入 super，避免消耗）
        if (!RingComponentUpgradeData.hasSingleBladeStack(
            context, this.getProperty().getItemInputOffset(), this.getProperty().getItemInputRange()
        )) {
            return false;
        }
        boolean matched = super.matches(context, level);
        if (matched) {
            // 匹配成功时输入谓词的消耗凭据仍未认领，供计划产物读取
            RingComponentUpgradeData.capture(context);
        }
        return matched;
    }

    @Override
    public int maxEfficiency() {
        // 单次铁砧砸击只升级一把刀
        return 1;
    }

    @Override
    public ItemStack assemble(InWorldRecipeContext context, HolderLookup.Provider provider) {
        // 父类构造时 extraOutcomes 尚未进入 InWorldRecipe.outcomes（StampingRecipe 构造在 super 内
        // 生成 outcomes，之后 addOutcome 不会同步），此处显式执行词条合并 outcome：
        // 先捕获匹配谓词的消耗凭据，再 super.assemble 让 predicates 消耗输入，最后执行 outcome。
        RingComponentUpgradeData.capture(context);
        ItemStack result = super.assemble(context, provider);
        this.getProperty().getExtraOutcomes().forEach(outcome -> outcome.acceptWithChance(context));
        return result;
    }

    @Override
    public List<ChanceItemStack> getResultItems() {
        // 展示用产物：target 刀（实际执行由 AutumniumAffixMergeOutcome 生成带词条的新刀）
        return List.of(ChanceItemStack.of(this.target, 1));
    }

    public Item getTarget() {
        return this.target;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<StampingRecipe> getSerializer() {
        // Serializer 运行时反序列化 target 并构造 AutumniumStampingRecipe（本类）
        return (RecipeSerializer<StampingRecipe>) (RecipeSerializer<?>) ModRecipeSerializers.AUTUMNIUM_STAMPING.get();
    }

    public static class Serializer implements RecipeSerializer<AutumniumStampingRecipe> {
        public static final MapCodec<AutumniumStampingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemIngredientPredicate.CODEC.listOf().optionalFieldOf("ingredients", List.of())
                .forGetter(AutumniumStampingRecipe::getInputItems),
            ChanceItemStack.CODEC.listOf().optionalFieldOf("results", List.of())
                .forGetter(AutumniumStampingRecipe::getResultItems),
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("target")
                .forGetter((AutumniumStampingRecipe recipe) -> BuiltInRegistries.ITEM.wrapAsHolder(recipe.getTarget()))
        ).apply(instance, (ingredients, results, target) ->
            new AutumniumStampingRecipe(ingredients, results, target.value())));

        public static final StreamCodec<RegistryFriendlyByteBuf, AutumniumStampingRecipe> STREAM_CODEC =
            StreamCodec.of(
                (buf, recipe) -> {
                    ItemIngredientPredicate.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.getInputItems());
                    ChanceItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.getResultItems());
                    buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(recipe.getTarget()));
                },
                buf -> {
                    List<ItemIngredientPredicate> ingredients = ItemIngredientPredicate.STREAM_CODEC
                        .apply(ByteBufCodecs.list()).decode(buf);
                    List<ChanceItemStack> results = ChanceItemStack.STREAM_CODEC
                        .apply(ByteBufCodecs.list()).decode(buf);
                    Item target = BuiltInRegistries.ITEM.get(buf.readResourceLocation());
                    return new AutumniumStampingRecipe(ingredients, results, target);
                }
            );

        @Override
        public MapCodec<AutumniumStampingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AutumniumStampingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
