package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.deerplus.init.AddonRecipeTypes;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.recipe.data.RingComponentUpgradeData;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lib.v2.util.predicate.ChanceItemStack;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.dubhe.anvilcraft.api.recipe.CauldronProcessing;
import dev.dubhe.anvilcraft.block.BurningHeaterBlock;
import dev.dubhe.anvilcraft.block.HeaterBlock;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.AbstractProcessRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.SuperHeatingRecipe;
import dev.dubhe.anvilcraft.recipe.component.HasCauldronSimple;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 秋枫五环刀 → 七环刀的高温熔炼升级配方。
 *
 * <p>使用 AnvilCraft 的高温熔炼机制：铁砧砸击底部有工作的电加热器或燃烧加热器的
 * 炼药锅/鱼缸，输入五环刀 + 2 个金属粒，生成七环刀并合并词条。</p>
 *
 * <p>产物由 {@link AutumniumAffixMergeOutcome} 以计划产物形式输出：
 * 炼药锅/普通容器走标准世界中配方提交，鱼缸则把位于鱼缸方块内的产物写入其输出槽。</p>
 *
 * <p>本配方需要合并词条，因此使用 {@link AddonRecipeTypes} 中的独立配方类型；不能再归入 AnvilCraft 的
 * {@code SUPER_HEATING_TYPE}，否则按 {@code SuperHeatingRecipe} 读取该类型的其他模组会抛
 * {@code ClassCastException}，或在加工时绕过本配方的 outcome。</p>
 */
public class AutumniumHeatingRecipe extends AbstractProcessRecipe<AutumniumHeatingRecipe> {
    private static final Vec3 INPUT_OFFSET = new Vec3(0.0, -0.375, 0.0);
    private static final Vec3 INPUT_RANGE = new Vec3(0.75, 0.75, 0.75);
    private static final Vec3 OUTPUT_OFFSET = new Vec3(0.0, -0.75, 0.0);

    private final Item target;

    public AutumniumHeatingRecipe(
        List<ItemIngredientPredicate> itemIngredients,
        List<ChanceItemStack> results,
        HasCauldronSimple hasCauldron,
        Item target
    ) {
        // 单次铁砧砸击只升级一把刀
        super(createProperty(itemIngredients, results, hasCauldron, target), 1);
        this.target = target;
    }

    @Override
    public boolean matches(InWorldRecipeContext context, Level level) {
        // 一次只能加工一把：输入区域必须恰好有一把大环刀，多把时不匹配（不进入 super，避免消耗）
        if (!RingComponentUpgradeData.hasSingleBladeStack(context, INPUT_OFFSET, INPUT_RANGE)) {
            return false;
        }
        boolean matched = super.matches(context, level);
        if (matched) {
            // 鱼缸批处理路线不会调用 assemble，必须在匹配成功时立刻保留消耗凭据
            RingComponentUpgradeData.capture(context);
        }
        return matched;
    }

    @Override
    public ItemStack assemble(InWorldRecipeContext context, HolderLookup.Provider provider) {
        // 输入谓词的消耗凭据会在父类 assemble 中被认领，升级 outcome 需要提前读取
        RingComponentUpgradeData.capture(context);
        return super.assemble(context, provider);
    }

    private static Property createProperty(
        List<ItemIngredientPredicate> itemIngredients,
        List<ChanceItemStack> results,
        HasCauldronSimple hasCauldron,
        Item target
    ) {
        Property property = new Property()
            .setItemInputOffset(INPUT_OFFSET)
            .setItemInputRange(INPUT_RANGE)
            .setInputItems(itemIngredients)
            .setItemOutputOffset(OUTPUT_OFFSET)
            // 不生成 SpawnItem 白板输出：输出由 AutumniumAffixMergeOutcome 生成带词条的新刀
            .setCauldronOffset(new Vec3i(0, -1, 0))
            .setHasCauldron(hasCauldron)
            .setCauldronProcessor(CauldronProcessing.SUPER_HEATING)
            .setBlockInputOffset(new Vec3i(0, -2, 0))
            .setInputBlocks(BlockStatePredicate.builder()
                .of(ModBlocks.HEATER.get(), ModBlocks.BURNING_HEATER.get())
                .with(HeaterBlock.OVERLOAD, false)
                .with(HeaterBlock.POWERED, false)
                .or()
                .with(BurningHeaterBlock.LEVEL, 2)
                .build());
        // 与本体高温熔炼一致：燃烧加热器配方消耗燃料
        property.addOutcome(new SuperHeatingRecipe.ConsumeFuel());
        property.addOutcome(new AutumniumAffixMergeOutcome(OUTPUT_OFFSET, target));
        return property;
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
    public RecipeSerializer<AutumniumHeatingRecipe> getSerializer() {
        return ModRecipeSerializers.AUTUMNIUM_HEATING.get();
    }

    @Override
    public RecipeType<AutumniumHeatingRecipe> getType() {
        return AddonRecipeTypes.AUTUMNIUM_HEATING_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<AutumniumHeatingRecipe> {
        public static final MapCodec<AutumniumHeatingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemIngredientPredicate.CODEC.listOf().optionalFieldOf("ingredients", List.of())
                .forGetter(AutumniumHeatingRecipe::getInputItems),
            ChanceItemStack.CODEC.listOf().optionalFieldOf("results", List.of())
                .forGetter(AutumniumHeatingRecipe::getResultItems),
            HasCauldronSimple.CODEC.fieldOf("hasCauldron")
                .orElse(HasCauldronSimple.empty().build())
                .forGetter(AutumniumHeatingRecipe::getHasCauldron),
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("target")
                .forGetter((AutumniumHeatingRecipe recipe) -> BuiltInRegistries.ITEM.wrapAsHolder(recipe.getTarget()))
        ).apply(instance, (ingredients, results, hasCauldron, target) ->
            new AutumniumHeatingRecipe(ingredients, results, hasCauldron, target.value())));

        public static final StreamCodec<RegistryFriendlyByteBuf, AutumniumHeatingRecipe> STREAM_CODEC =
            StreamCodec.of(
                (buf, recipe) -> {
                    ItemIngredientPredicate.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.getInputItems());
                    ChanceItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.getResultItems());
                    HasCauldronSimple.STREAM_CODEC.encode(buf, recipe.getHasCauldron());
                    buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(recipe.getTarget()));
                },
                buf -> {
                    List<ItemIngredientPredicate> ingredients = ItemIngredientPredicate.STREAM_CODEC
                        .apply(ByteBufCodecs.list()).decode(buf);
                    List<ChanceItemStack> results = ChanceItemStack.STREAM_CODEC
                        .apply(ByteBufCodecs.list()).decode(buf);
                    HasCauldronSimple hasCauldron = HasCauldronSimple.STREAM_CODEC.decode(buf);
                    Item target = BuiltInRegistries.ITEM.get(buf.readResourceLocation());
                    return new AutumniumHeatingRecipe(ingredients, results, hasCauldron, target);
                }
            );

        @Override
        public MapCodec<AutumniumHeatingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AutumniumHeatingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
