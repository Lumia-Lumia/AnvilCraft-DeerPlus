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
import dev.dubhe.anvilcraft.block.power.consumer.HeaterBlock;
import dev.dubhe.anvilcraft.block.workstation.BurningHeaterBlock;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.recipe.anvil.outcome.ConsumeBurningHeaterFuel;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.AbstractProcessRecipe;
import dev.dubhe.anvilcraft.recipe.component.HasCauldronSimple;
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
 */
public class AutumniumHeatingRecipe extends AbstractProcessRecipe<AutumniumHeatingRecipe> {
    private static final Vec3 INPUT_OFFSET = new Vec3(0.0, -0.375, 0.0);
    private static final Vec3 INPUT_RANGE = new Vec3(0.75, 0.75, 0.75);
    private static final Vec3 OUTPUT_OFFSET = new Vec3(0.0, -0.75, 0.0);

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
                buf.writeIdentifier(BuiltInRegistries.ITEM.getKey(recipe.getTarget()));
            },
            buf -> {
                List<ItemIngredientPredicate> ingredients = ItemIngredientPredicate.STREAM_CODEC
                    .apply(ByteBufCodecs.list()).decode(buf);
                List<ChanceItemStack> results = ChanceItemStack.STREAM_CODEC
                    .apply(ByteBufCodecs.list()).decode(buf);
                HasCauldronSimple hasCauldron = HasCauldronSimple.STREAM_CODEC.decode(buf);
                Item target = BuiltInRegistries.ITEM.getValue(buf.readIdentifier());
                return new AutumniumHeatingRecipe(ingredients, results, hasCauldron, target);
            }
        );

    public static final RecipeSerializer<AutumniumHeatingRecipe> SERIALIZER =
        new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final Item target;

    public AutumniumHeatingRecipe(
        List<ItemIngredientPredicate> itemIngredients,
        List<ChanceItemStack> results,
        HasCauldronSimple hasCauldron,
        Item target
    ) {
        super(createProperty(itemIngredients, results, hasCauldron, target), 1);
        this.target = target;
    }

    @Override
    public boolean matches(InWorldRecipeContext context, Level level) {
        if (!RingComponentUpgradeData.hasSingleBladeStack(context, INPUT_OFFSET, INPUT_RANGE)) {
            return false;
        }
        boolean matched = super.matches(context, level);
        if (matched) {
            RingComponentUpgradeData.capture(context);
        }
        return matched;
    }

    @Override
    public ItemStack assemble(InWorldRecipeContext context) {
        RingComponentUpgradeData.capture(context);
        return super.assemble(context);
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
        property.addOutcome(new ConsumeBurningHeaterFuel(4800));
        property.addOutcome(new AutumniumAffixMergeOutcome(OUTPUT_OFFSET, target));
        return property;
    }

    @Override
    public List<ChanceItemStack> getResultItems() {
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
}
