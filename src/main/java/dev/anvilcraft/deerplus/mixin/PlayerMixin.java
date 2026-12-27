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
 *
 * <p>大环刀已在物品能力层禁用原版 {@code SWORD_SWEEP}；满蓄力命中时需要读取
 * 攻击流程中的最终直击伤害，公开事件没有等价的命中后数值，因此保留这一处注入。</p>
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    /**
     * 满蓄力命中时取消直击数值：直击目标也按该目标的横扫伤害结算，周围目标逐一按自身直击效果复算。
     * 未满蓄力不触发真实横扫，保留原版直击。不受原版横扫 flag2 条件限制。
     */
    @WrapOperation(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean trueSweepOnAttack(
        Entity target,
        DamageSource source,
        float amount,
        Operation<Boolean> original,
        @Local(ordinal = 0) ItemStack weapon,
        @Local(ordinal = 2) float attackStrengthScale,
        @Local(ordinal = 3) float f3
    ) {
        Player self = (Player) (Object) this;
        if (!(weapon.getItem() instanceof RingedAutumniumBroadswordItem) || attackStrengthScale < 0.9F) {
            return original.call(target, source, amount);
        }
        boolean hit = original.call(target, source, TrueSweepHelper.applySweepingEdge(self, f3));
        TrueSweepHelper.sweepAround(
            self, target.getBoundingBox().inflate(2.5, 1.0, 2.5), source, attackStrengthScale, target
        );
        return hit;
    }
}
