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
 * 真实横扫（命中链路）：秋枫大环刀攻击目标时（无论命中与否）触发大范围横扫。
 *
 * <p>原版横扫的伤害与特效已由 {@code SweepAttackEvent} 禁用；命中后的真实横扫需要读取
 * 攻击流程中的最终直击伤害，公开事件没有等价的命中后数值，因此保留这一处注入。</p>
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    /**
     * 攻击目标时（无论命中与否）触发大范围横扫，伤害与直击相同。
     * 不受原版横扫 flag2 条件（疾跑/站地/移动速度）限制，与挥空横扫一致。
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
        @Local(ordinal = 3) float f3
    ) {
        boolean hit = original.call(target, source, amount);
        if (weapon.getItem() instanceof RingedAutumniumBroadswordItem) {
            TrueSweepHelper.sweepAround(
                (Player) (Object) this, target.getBoundingBox().inflate(2.5, 1.0, 2.5), source, f3, target
            );
        }
        return hit;
    }
}
