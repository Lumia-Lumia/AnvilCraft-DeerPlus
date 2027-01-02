package dev.anvilcraft.deerplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 逐鹿词条：使物品在附魔台上附魔时无需达到等级要求（保留青金石检查）。
 */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Shadow
    @Final
    private Container enchantSlots;

    @WrapOperation(
        method = "clickMenuButton",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z",
            ordinal = 1
        )
    )
    private boolean vyingBypassLevelCost(Player player, Operation<Boolean> original) {
        if (AffixHelper.hasVying(this.enchantSlots.getItem(0))) {
            return true;
        }
        return original.call(player);
    }
}
