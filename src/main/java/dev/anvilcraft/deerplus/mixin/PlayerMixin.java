package dev.anvilcraft.deerplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.deerplus.util.TrueSweepHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 真实横扫（命中链路）：秋枫大环刀满蓄力攻击目标时，直击目标与周围目标统一按横扫伤害结算。
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapOperation(
        method = "attack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private boolean trueSweepOnAttack(
        Entity target,
        DamageSource source,
        float amount,
        Operation<Boolean> original,
        @Local(ordinal = 0) ItemStack weapon,
        @Local(ordinal = 1) float attackStrengthScale
    ) {
        Player self = (Player) (Object) this;
        if (!(weapon.getItem() instanceof RingedAutumniumBroadswordItem) || attackStrengthScale < 0.9F) {
            return original.call(target, source, amount);
        }
        boolean hit = original.call(target, source, TrueSweepHelper.applySweepingEdge(self, amount));
        TrueSweepHelper.sweepAround(
            self, target.getBoundingBox().inflate(2.5, 1.0, 2.5), source, attackStrengthScale, target
        );
        return hit;
    }
}
