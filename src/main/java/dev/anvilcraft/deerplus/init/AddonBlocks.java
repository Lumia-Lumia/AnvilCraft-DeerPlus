package dev.anvilcraft.deerplus.init;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import static dev.anvilcraft.deerplus.AnvilCraftDeerPlus.REGISTRUM;

public class AddonBlocks {
    static {
        REGISTRUM.defaultCreativeTab(AddonItemGroups.ADDON_ITEMS.getKey());
    }

    public static final BlockEntry<Block> AUTUMNIUM_ALLOY_BLOCK = REGISTRUM
        .block("autumnium_alloy_block", Block::new)
        .simpleItem()
        .recipe((ctx, prov) -> {
            // 9 Autumnium Alloy → 1 Autumnium Alloy Block
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.BUILDING_BLOCKS, ctx.getEntry())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', AddonItems.AUTUMNIUM_ALLOY.get())
                .unlockedBy("has_autumnium_alloy",
                    prov.has(AddonItems.AUTUMNIUM_ALLOY.get()))
                .save(prov);

            // 1 Autumnium Alloy Block → 9 Autumnium Alloy
            ShapelessRecipeBuilder.shapeless(
                    prov.getItems(),
                    RecipeCategory.MISC,
                    AddonItems.AUTUMNIUM_ALLOY.get(),
                    9
                )
                .requires(ctx.getEntry())
                .unlockedBy("has_autumnium_alloy_block",
                    prov.has(ctx.getEntry()))
                .save(prov, ResourceKey.create(Registries.RECIPE, AnvilCraftDeerPlus.of("autumnium_alloy_from_block")));

            // 1 铜锭 + 1 陶瓦 + 1 is_autumnium_component → 1 Autumnium Alloy
            ShapelessRecipeBuilder.shapeless(
                    prov.getItems(),
                    RecipeCategory.MISC,
                    AddonItems.AUTUMNIUM_ALLOY.get(),
                    1
                )
                .requires(Items.COPPER_INGOT)
                .requires(Items.TERRACOTTA)
                .requires(ModTags.IS_AUTUMNIUM_COMPONENT)
                .unlockedBy("has_autumnium_component",
                    prov.has(ModTags.IS_AUTUMNIUM_COMPONENT))
                .save(prov, ResourceKey.create(Registries.RECIPE, AnvilCraftDeerPlus.of("autumnium_alloy_from_components")));
        })
        .register();

    public static void register() {
    }
}
