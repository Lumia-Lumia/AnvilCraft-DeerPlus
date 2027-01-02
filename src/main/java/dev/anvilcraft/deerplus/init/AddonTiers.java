package dev.anvilcraft.deerplus.init;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * 秋枫工具材料。
 *
 * <p>耐久 254（非 255，避免与刀词条上限 MAX_LEVEL=255 撞车混淆），
 * 挖掘等级为铁，不可用任何材料在铁砧/工作台中修复。</p>
 */
public final class AddonTiers {
    private static final TagKey<Item> NO_REPAIR_ITEMS = TagKey.create(
        Registries.ITEM, AnvilCraftDeerPlus.of("empty_repair_items")
    );

    public static final ToolMaterial AUTUMNIUM = new ToolMaterial(
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        254,
        6.0f,
        2.0f,
        14,
        NO_REPAIR_ITEMS
    );

    private AddonTiers() {
    }
}
