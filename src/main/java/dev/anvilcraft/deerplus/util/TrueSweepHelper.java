package dev.anvilcraft.deerplus.util;

import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.jspecify.annotations.Nullable;

/**
 * 秋枫大环刀真实横扫的共享工具。
 */
public final class TrueSweepHelper {
    private TrueSweepHelper() {
    }

    public static void sweepOnMiss(Player player, float attackStrengthScale) {
        if (player.level().isClientSide()) return;
        if (!(player.getMainHandItem().getItem() instanceof RingedAutumniumBroadswordItem)) return;
        if (!Float.isFinite(attackStrengthScale) || attackStrengthScale < 0.9F) return;
        if (player.getAttackStrengthScale(0.5F) < 0.9F) return;

        DamageSource source = player.damageSources().playerAttack(player);
        Vec3 look = player.getLookAngle();
        Vec3 center = player.getEyePosition().add(look.x * 1.5, look.y * 1.5, look.z * 1.5);
        sweepAround(player, new AABB(center, center).inflate(2.5, 1.0, 2.5), source, attackStrengthScale, null);
        player.resetAttackStrengthTicker();
    }

    public static void sweepAround(
        Player self, AABB area, DamageSource source, float attackStrengthScale, @Nullable Entity exclude
    ) {
        int sweepLevel = getSweepingEdgeLevel(self);
        for (LivingEntity living : self.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (living != self
                && living != exclude
                && !self.isAlliedTo(living)
                && (!(living instanceof ArmorStand armorStand) || !armorStand.isMarker())
            ) {
                float damage = getSweepDamage(self, living, source, attackStrengthScale, sweepLevel);
                living.knockback(
                    0.4F,
                    Mth.sin(self.getYRot() * (float) (Math.PI / 180.0)),
                    -Mth.cos(self.getYRot() * (float) (Math.PI / 180.0)),
                    source,
                    damage
                );
                living.hurtOrSimulate(source, damage);
                if (self.level() instanceof ServerLevel serverLevel) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, living, source);
                }
            }
        }
        self.level().playSound(
            null, self.getX(), self.getY(), self.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, self.getSoundSource(), 1.0F, 1.0F
        );
        if (self.level() instanceof ServerLevel serverLevel) {
            double dx = -Mth.sin(self.getYRot() * (float) (Math.PI / 180.0));
            double dz = Mth.cos(self.getYRot() * (float) (Math.PI / 180.0));
            serverLevel.sendParticles(
                ParticleTypes.SWEEP_ATTACK,
                self.getX() + dx,
                self.getY(0.5),
                self.getZ() + dz,
                0, dx, 0.0, dz, 0.0
            );
        }
    }

    public static float applySweepingEdge(Player self, float directDamage) {
        return applySweepingEdge(directDamage, getSweepingEdgeLevel(self));
    }

    private static int getSweepingEdgeLevel(Player self) {
        Holder<Enchantment> sweepingEdge = self.level().registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.SWEEPING_EDGE);
        return self.getMainHandItem().getEnchantmentLevel(sweepingEdge);
    }

    private static float applySweepingEdge(float directDamage, int sweepLevel) {
        if (sweepLevel > 0) {
            return (float) Math.floor(directDamage * Math.sqrt(sweepLevel + 1));
        }
        return directDamage;
    }

    private static float getSweepDamage(
        Player self, LivingEntity target, DamageSource source, float attackStrengthScale, int sweepLevel
    ) {
        float directDamage = getDirectDamage(self, target, source, attackStrengthScale);
        return applySweepingEdge(directDamage, sweepLevel);
    }

    private static float getDirectDamage(
        Player self, LivingEntity target, DamageSource source, float attackStrengthScale
    ) {
        ItemStack weapon = self.getMainHandItem();
        float baseDamage = (float) self.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float enchantDamage = 0.0F;
        if (self.level() instanceof ServerLevel serverLevel) {
            enchantDamage = EnchantmentHelper.modifyDamage(serverLevel, weapon, target, source, baseDamage) - baseDamage;
        }
        float charge = Math.clamp(attackStrengthScale, 0.0F, 1.0F);
        float damage = baseDamage * (0.2F + charge * charge * 0.8F);
        enchantDamage *= charge;
        damage += weapon.getItem().getAttackDamageBonus(target, damage, source);
        boolean critical = charge > 0.9F
            && self.fallDistance > 0.0F
            && !self.onGround()
            && !self.onClimbable()
            && !self.isInWater()
            && !self.hasEffect(MobEffects.BLINDNESS)
            && !self.isPassenger()
            && !self.isSprinting();
        CriticalHitEvent criticalEvent = CommonHooks.fireCriticalHit(
            self, target, critical, critical ? 1.5F : 1.0F
        );
        if (criticalEvent.isCriticalHit()) {
            damage *= criticalEvent.getDamageMultiplier();
        }
        return damage + enchantDamage;
    }
}
