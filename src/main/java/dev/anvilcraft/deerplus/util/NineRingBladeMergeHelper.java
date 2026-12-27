package dev.anvilcraft.deerplus.util;

import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.init.AddonItems;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.item.property.component.BladeAffixes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Map;

/**
 * 两把九环刀在铁砧中的合并逻辑。
 *
 * <p>词条等级取两者最小值；魔咒按原版规则（兼容性、等级上限）合并；结果满耐久且
 * REPAIR_COST 归零；逐鹿等级按「相同 +1、不同取最大、上限 10」规则合并。</p>
 */
public final class NineRingBladeMergeHelper {
    private NineRingBladeMergeHelper() {
    }

    public static boolean isMerge(ItemStack left, ItemStack right) {
        return !right.isEmpty()
            && left.is(right.getItem())
            && left.is(AddonItems.AUTUMNIUM_RING_BLADE_9.get())
            && right.is(AddonItems.AUTUMNIUM_RING_BLADE_9.get());
    }

    public static ItemStack merge(ItemStack left, ItemStack right) {
        ItemStack result = left.copy();

        BladeAffixes la = AffixHelper.getBladeAffixes(left);
        BladeAffixes ra = AffixHelper.getBladeAffixes(right);
        BladeAffixes merged = new BladeAffixes(
            Math.min(la.chopper(), ra.chopper()),
            Math.min(la.decapitator(), ra.decapitator()),
            Math.min(la.dispossessor(), ra.dispossessor())
        );
        AffixHelper.setBladeAffixes(result, merged);

        ItemEnchantments leftEnch = EnchantmentHelper.getEnchantmentsForCrafting(left);
        ItemEnchantments rightEnch = EnchantmentHelper.getEnchantmentsForCrafting(right);
        ItemEnchantments.Mutable mergedEnch = new ItemEnchantments.Mutable(leftEnch);
        for (Map.Entry<Holder<Enchantment>, Integer> entry : rightEnch.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            Enchantment enchantment = holder.value();
            if (!enchantment.canEnchant(result)) continue;
            boolean compatible = true;
            for (Holder<Enchantment> existing : mergedEnch.keySet()) {
                if (!existing.equals(holder) && !Enchantment.areCompatible(holder, existing)) {
                    compatible = false;
                    break;
                }
            }
            if (!compatible) continue;
            int existingLevel = mergedEnch.getLevel(holder);
            int level = entry.getValue();
            level = existingLevel == level ? level + 1 : Math.max(level, existingLevel);
            level = Math.min(level, enchantment.getMaxLevel());
            mergedEnch.set(holder, level);
        }
        result.set(DataComponents.ENCHANTMENTS, mergedEnch.toImmutable());

        result.setDamageValue(0);
        result.set(DataComponents.REPAIR_COST, 0);

        int vyingLeft = AffixHelper.getVyingLevel(left);
        int vyingRight = AffixHelper.getVyingLevel(right);
        int vyingMerged;
        if (vyingLeft == 0 && vyingRight == 0) {
            vyingMerged = 0;
        } else if (vyingLeft == vyingRight) {
            vyingMerged = Math.min(10, vyingLeft + 1);
        } else {
            vyingMerged = Math.max(vyingLeft, vyingRight);
        }
        if (vyingMerged > 0) {
            result.set(AddonComponents.VYING, vyingMerged);
        }
        return result;
    }
}
