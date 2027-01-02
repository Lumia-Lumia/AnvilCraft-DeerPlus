package dev.anvilcraft.deerplus.item;

import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jspecify.annotations.Nullable;

/**
 * 秋枫大环刀（三环/五环/七环/九环）。
 *
 * <p>持有破竹/枭首/豪夺词条（由合成/升级时使用的金属粒决定），三/五/七环刀持「偏安」，
 * 九环刀持「逐鹿」。拥有真实横扫：即使攻击未命中目标也触发横扫之刃效果。</p>
 */
public class RingedAutumniumBroadswordItem extends Item {
    public RingedAutumniumBroadswordItem(
        ToolMaterial material, int attackDamageModifier, float attackSpeedModifier, Properties properties
    ) {
        super(properties.sword(material, attackDamageModifier, attackSpeedModifier));
    }

    /**
     * 大环刀的原版横扫由本模组的 {@code TrueSweepHelper} 接管，因此不声明 SWORD_SWEEP 能力。
     */
    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        return ability != ItemAbilities.SWORD_SWEEP && super.canPerformAction(stack, ability);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        // 偏安物品在背包中持续吸收外部来源的附魔，确保其始终失效
        AffixHelper.absorbEnchantments(stack);
    }
}
