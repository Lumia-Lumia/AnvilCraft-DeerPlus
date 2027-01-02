package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.recipe.data.RingComponentUpgradeData;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import dev.anvilcraft.lib.v2.util.predicate.ChanceItemStack;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.StampingRecipe;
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
 */
public class AutumniumStampingRecipe extends StampingRecipe {
    private static final Vec3 OUTPUT_OFFSET = new Vec3(0.0, -1.0, 0.0);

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
                buf.writeIdentifier(BuiltInRegistries.ITEM.getKey(recipe.getTarget()));
            },
            buf -> {
                List<ItemIngredientPredicate> ingredients = ItemIngredientPredicate.STREAM_CODEC
                    .apply(ByteBufCodecs.list()).decode(buf);
                List<ChanceItemStack> results = ChanceItemStack.STREAM_CODEC
                    .apply(ByteBufCodecs.list()).decode(buf);
                Item target = BuiltInRegistries.ITEM.getValue(buf.readIdentifier());
                return new AutumniumStampingRecipe(ingredients, results, target);
            }
        );

    public static final RecipeSerializer<AutumniumStampingRecipe> SERIALIZER =
        new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final Item target;

    public AutumniumStampingRecipe(
        List<ItemIngredientPredicate> itemIngredients, List<ChanceItemStack> results, Item target
    ) {
        super(itemIngredients, List.of());
        this.target = target;
        this.getProperty().setItemOutputOffset(OUTPUT_OFFSET);
        this.getProperty().addOutcome(new AutumniumAffixMergeOutcome(OUTPUT_OFFSET, target));
    }

    @Override
    public boolean matches(InWorldRecipeContext context, Level level) {
        if (!RingComponentUpgradeData.hasSingleBladeStack(
            context, this.getProperty().getItemInputOffset(), this.getProperty().getItemInputRange()
        )) {
            return false;
        }
        boolean matched = super.matches(context, level);
        if (matched) {
            RingComponentUpgradeData.capture(context);
        }
        return matched;
    }

    @Override
    public int maxEfficiency() {
        return 1;
    }

    @Override
    public ItemStack assemble(InWorldRecipeContext context) {
        RingComponentUpgradeData.capture(context);
        ItemStack result = super.assemble(context);
        this.getProperty().getExtraOutcomes().forEach(outcome -> outcome.acceptWithChance(context));
        return result;
    }

    @Override
    public List<ChanceItemStack> getResultItems() {
        return List.of(ChanceItemStack.of(this.target, 1));
    }

    public Item getTarget() {
        return this.target;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<StampingRecipe> getSerializer() {
        return (RecipeSerializer<StampingRecipe>) (RecipeSerializer<?>) ModRecipeSerializers.AUTUMNIUM_STAMPING.get();
    }
}
