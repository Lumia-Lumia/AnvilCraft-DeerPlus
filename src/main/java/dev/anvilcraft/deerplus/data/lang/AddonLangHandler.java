package dev.anvilcraft.deerplus.data.lang;

import dev.anvilcraft.deerplus.AddonConfig;
import dev.anvilcraft.lib.v2.config.ConfigData;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class AddonLangHandler {

    public static void init(RegistrumLangProvider provider) {
        ConfigData.readConfigClass(provider, AddonConfig.class);

        // Affixes（格式参考铁砧工艺：词条名 + 冒号 + 描述）
        provider.add("affix.anvilcraft_deerplus.tranquil",
            "Tranquil: Cannot be enchanted or disenchanted; all enchantments are disabled");
        provider.add("affix.anvilcraft_deerplus.vying",
            "Vying %s: Enchanting costs no experience; boosts rare drops with level");
        provider.add("affix.anvilcraft_deerplus.chopper",
            "Chopper %s: Makes the sword deal more damage");
        provider.add("affix.anvilcraft_deerplus.decapitator",
            "Decapitator %s: Beheading effect independent of the Beheading enchantment");
        provider.add("affix.anvilcraft_deerplus.dispossessor",
            "Dispossessor %s: Increases the amount of drops");

        // Tooltips
        provider.add("item.anvilcraft_deerplus.autumnium_alloy.desc",
            "A composite material filled with autumn magic");
        provider.add("block.anvilcraft_deerplus.autumnium_alloy_block.desc",
            "A large block filled with autumn magic");
        provider.add("item.anvilcraft_deerplus.autumnium_alloy_block.desc",
            "A large block filled with autumn magic");

        provider.add("item.anvilcraft_deerplus.autumnium_resonator.desc",
            "Compatible with all tool types. Hold right-click to resonate-mine most blocks. Cannot switch tool types");
        provider.add("item.anvilcraft_deerplus.autumnium_ionocraft.desc",
            "Grants creative flight when worn\nConsumes durability over time");
        provider.add("item.anvilcraft_deerplus.ringed_autumnium_broadsword_3.desc",
            "A Chinese greatsword with the True Sweep property");
        provider.add("item.anvilcraft_deerplus.ringed_autumnium_broadsword_5.desc",
            "A Chinese greatsword with the True Sweep property");
        provider.add("item.anvilcraft_deerplus.ringed_autumnium_broadsword_7.desc",
            "A Chinese greatsword with the True Sweep property");
        provider.add("item.anvilcraft_deerplus.ringed_autumnium_broadsword_9.desc",
            "A Chinese greatsword with the True Sweep property");

        // Special celestial bodies (CFA interface reads screen.anvilcraft.cfa.class.special.{name})
        provider.add("screen.anvilcraft.cfa.class.special.flower_planet", "Flower Planet");
        provider.add("screen.anvilcraft.cfa.class.special.forest_planet", "Forest Planet");
        provider.add("screen.anvilcraft.cfa.class.special.fruit_planet", "Fruit Planet");
        provider.add("screen.anvilcraft.cfa.class.special.crystal_planet", "Crystal Planet");
        provider.add("screen.anvilcraft.cfa.class.special.mole_of_moles", "A Mole of Moles");
    }
}
