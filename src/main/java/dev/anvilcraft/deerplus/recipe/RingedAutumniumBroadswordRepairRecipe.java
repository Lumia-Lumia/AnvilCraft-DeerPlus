package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

/**
 * 秋枫大环刀的工作台修复配方。
 */
public class RingedAutumniumBroadswordRepairRecipe extends ShapelessRecipe {
    public static final MapCodec<RingedAutumniumBroadswordRepairRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
        CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(RingedAutumniumBroadswordRepairRecipe::result),
        Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(r -> r.ingredientList)
    ).apply(instance, RingedAutumniumBroadswordRepairRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RingedAutumniumBroadswordRepairRecipe> STREAM_CODEC =
        StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfo,
            ItemStackTemplate.STREAM_CODEC, RingedAutumniumBroadswordRepairRecipe::result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), r -> r.ingredientList,
            RingedAutumniumBroadswordRepairRecipe::new
        );

    public static final RecipeSerializer<RingedAutumniumBroadswordRepairRecipe> SERIALIZER =
        new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final List<Ingredient> ingredientList;

    public RingedAutumniumBroadswordRepairRecipe(
        Recipe.CommonInfo commonInfo,
        CraftingRecipe.CraftingBookInfo bookInfo,
        ItemStackTemplate result,
        List<Ingredient> ingredients
    ) {
        super(commonInfo, bookInfo, result, ingredients);
        this.ingredientList = ingredients;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>) ModRecipeSerializers.AUTUMNIUM_RING_BLADE_REPAIR.get();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof RingedAutumniumBroadswordItem) {
                ItemStack result = stack.copy();
                result.setDamageValue(0);
                return result;
            }
        }
        return super.assemble(input);
    }
}
