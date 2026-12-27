package dev.anvilcraft.deerplus.util;

import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 秋枫大环刀真实横扫的共享工具。
 */
public final class TrueSweepHelper {
    private TrueSweepHelper() {
    }

    /**
     * 攻击挥空（左键空气/方块）时，在玩家面前触发一次真实横扫。
     */
    public static void sweepOnMiss(Player player) {
        if (player.level().isClientSide) return;
        if (!(player.getMainHandItem().getItem() instanceof RingedAutumniumBroadswordItem)) return;
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return;

        DamageSource source = player.damageSources().playerAttack(player);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 look = player.getLookAngle();
        Vec3 center = player.getEyePosition().add(look.x * 1.5, look.y * 1.5, look.z * 1.5);
        sweepAround(player, new AABB(center, center).inflate(2.5, 1.0, 2.5), source, damage, null);
    }

    /**
     * 对玩家周围实体造成横扫伤害。真实横扫伤害 = 直击伤害 × √(横扫之刃等级 + 1)，向下取整；
     * 无横扫之刃时保持直击伤害不变。
     */
    public static void sweepAround(Player self, AABB area, DamageSource source, float damage, Entity exclude) {
        Holder<Enchantment> sweepingEdge = self.level().registryAccess()
            .registryOrThrow(Registries.ENCHANTMENT)
            .getHolderOrThrow(Enchantments.SWEEPING_EDGE);
        int sweepLevel = self.getMainHandItem().getEnchantmentLevel(sweepingEdge);
        if (sweepLevel > 0) {
            damage = (float) Math.floor(damage * Math.sqrt(sweepLevel + 1));
        }
        for (LivingEntity living : self.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (living != self
                && living != exclude
                && !self.isAlliedTo(living)
                && (!(living instanceof ArmorStand) || !((ArmorStand) living).isMarker())
            ) {
                living.knockback(
                    0.4F,
                    Mth.sin(self.getYRot() * (float) (Math.PI / 180.0)),
                    -Mth.cos(self.getYRot() * (float) (Math.PI / 180.0))
                );
                living.hurt(source, damage);
                if (self.level() instanceof ServerLevel serverLevel) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, living, source);
                }
            }
        }
        self.level().playSound(
            null, self.getX(), self.getY(), self.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, self.getSoundSource(), 1.0F, 1.0F
        );
        self.sweepAttack();
    }
}
