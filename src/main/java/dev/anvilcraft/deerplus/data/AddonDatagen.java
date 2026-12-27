package dev.anvilcraft.deerplus.data;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.data.lang.AddonLangHandler;
import dev.anvilcraft.deerplus.data.recipe.AddonRecipeHandler;
import dev.anvilcraft.deerplus.data.tag.AddonTagHandler;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;

import static dev.anvilcraft.deerplus.AnvilCraftDeerPlus.REGISTRUM;

public class AddonDatagen {
    /**
     * 初始化生成器
     */
    public static void init() {
        REGISTRUM.addDataGenerator(ProviderType.LANG, AddonLangHandler::init);
        REGISTRUM.addDataGenerator(ProviderType.ITEM_TAGS, AddonTagHandler::initItemTags);
        REGISTRUM.addDataGenerator(ProviderType.RECIPE, AddonRecipeHandler::init);
    }
}
