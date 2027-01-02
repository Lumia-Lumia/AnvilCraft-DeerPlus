package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.item.property.component.BladeAffixes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * 秋枫三环刀的工作台合成配方。
 */
public class RingedAutumniumBroadswordCraftingRecipe extends ShapedRecipe {
    public static final MapCodec<RingedAutumniumBroadswordCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
        CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
        ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(RingedAutumniumBroadswordCraftingRecipe::autumniumResult)
    ).apply(instance, RingedAutumniumBroadswordCraftingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RingedAutumniumBroadswordCraftingRecipe> STREAM_CODEC =
        StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
            ItemStackTemplate.STREAM_CODEC, RingedAutumniumBroadswordCraftingRecipe::autumniumResult,
            RingedAutumniumBroadswordCraftingRecipe::new
        );

    public static final RecipeSerializer<RingedAutumniumBroadswordCraftingRecipe> SERIALIZER =
        new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final ItemStackTemplate resultTemplate;

    public RingedAutumniumBroadswordCraftingRecipe(
        Recipe.CommonInfo commonInfo,
        CraftingRecipe.CraftingBookInfo bookInfo,
        ShapedRecipePattern pattern,
        ItemStackTemplate result
    ) {
        super(commonInfo, bookInfo, pattern, result);
        this.resultTemplate = result;
    }

    public ItemStackTemplate autumniumResult() {
        return this.resultTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return (RecipeSerializer<ShapedRecipe>) (RecipeSerializer<?>) ModRecipeSerializers.AUTUMNIUM_RING_BLADE_CRAFTING.get();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack result = super.assemble(input);
        int chopper = 0;
        int decapitator = 0;
        int dispossessor = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(Items.IRON_NUGGET)) {
                chopper++;
            } else if (stack.is(Items.COPPER_NUGGET)) {
                decapitator++;
            } else if (stack.is(Items.GOLD_NUGGET)) {
                dispossessor++;
            }
        }
        AffixHelper.setBladeAffixes(result, new BladeAffixes(chopper, decapitator, dispossessor));
        return result;
    }
}
