package dev.anvilcraft.deerplus.item;

import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.init.AddonTiers;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.dubhe.anvilcraft.item.tool.ResonatorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 秋枫共振器。
 *
 * <p>持有词条「偏安」。仅有共振器形态（不可切换为具体工具形态），可共振挖掘，
 * 无法在铁砧中修复，无法附魔，无法被砂轮祛魔。</p>
 */
public class AutumniumResonatorItem extends ResonatorItem {
    /**
     * 基础攻击伤害（共振器形态）。
     * ResonatorItem.createAttributes 实际攻击 = 1 + attackDamage + tierBonus（tier=2），
     * 故 3 → 实际 6。
     */
    private static final float BASE_ATTACK_DAMAGE = 3;

    public AutumniumResonatorItem(Properties properties) {
        super(
            AddonTiers.AUTUMNIUM,
            BASE_ATTACK_DAMAGE,
            -2.8f,
            properties.component(AddonComponents.TRANQUIL, Unit.INSTANCE)
        );
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        AffixHelper.absorbEnchantments(stack);
    }

    @Override
    public void appendItemTooltip(
        ItemStack stack,
        Item.TooltipContext context,
        TooltipDisplay tooltipDisplay,
        Consumer<Component> tooltipAdder,
        TooltipFlag flag
    ) {
        // 秋枫共振器无法切换工具类型，跳过 ResonatorItem 的通用「切换模式」提示。
        // 物品描述由 AddonTooltipEventListener 基于 .desc 翻译键统一添加。
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool == null || !tool.isCorrectForDrops(state)) {
            return false;
        }
        return !state.is(this.getMaterial().incorrectBlocksForDrops());
    }
}
