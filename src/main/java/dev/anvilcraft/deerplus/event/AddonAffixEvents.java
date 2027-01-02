package dev.anvilcraft.deerplus.event;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.item.AutumniumIonocraftItem;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.item.property.component.BladeAffixes;
import dev.anvilcraft.deerplus.util.NineRingBladeMergeHelper;
import dev.dubhe.anvilcraft.init.enchantment.ModEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 词条效果与附魔台/铁砧/砂轮交互事件监听器。
 */
@EventBusSubscriber(modid = AnvilCraftDeerPlus.MOD_ID)
public class AddonAffixEvents {
    private AddonAffixEvents() {
    }

    /** 飘升机飞行状态同步（供其他客户端粒子渲染精确判断）。 */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            AutumniumIonocraftItem.playerTick(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerXpLevelChange(PlayerXpEvent.LevelChange event) {
        if (event.getLevels() >= 0) return;
        Player player = event.getEntity();
        if (player.containerMenu instanceof EnchantmentMenu menu
            && AffixHelper.hasVying(menu.getSlot(0).getItem())) {
            event.setCanceled(true);
            return;
        }
        if (player.containerMenu instanceof AnvilMenu menu
            && AffixHelper.hasVying(menu.getSlot(0).getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerXpChange(PlayerXpEvent.XpChange event) {
        if (event.getAmount() >= 0) return;
        Player player = event.getEntity();
        if (player.containerMenu instanceof AnvilMenu menu
            && AffixHelper.hasVying(menu.getSlot(0).getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (AffixHelper.hasTranquil(left) || AffixHelper.hasTranquil(right)) {
            event.setCanceled(true);
            return;
        }
        if (!usesVanillaAnvilCalculation(event.getPlayer().containerMenu)) return;
        if (!NineRingBladeMergeHelper.isMerge(left, right)) return;
        event.setOutput(NineRingBladeMergeHelper.merge(left, right));
        event.setXpCost(0);
        event.setMaterialCost(0);
    }

    @SubscribeEvent
    public static void onAnvilRepair(AnvilCraftEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!(player.containerMenu instanceof AnvilMenu)) return;
        ItemStack left = event.getLeft();
        if (usesVanillaAnvilCalculation(player.containerMenu)
            && NineRingBladeMergeHelper.isMerge(left, event.getRight())) {
            return;
        }
        ItemStack output = event.getOutput();
        if (!AffixHelper.hasVying(output)) return;
        output.set(
            DataComponents.REPAIR_COST,
            Math.max(0, left.getOrDefault(DataComponents.REPAIR_COST, 0))
        );
    }

    /**
     * 菜单是否使用原版 {@code AnvilMenu#createResultInternal} 计算流程。
     */
    private static boolean usesVanillaAnvilCalculation(AbstractContainerMenu menu) {
        if (!(menu instanceof AnvilMenu)) return false;
        Class<?> clazz = menu.getClass();
        while (clazz != null && clazz != AnvilMenu.class) {
            try {
                clazz.getDeclaredMethod("createResultInternal");
                return false;
            } catch (NoSuchMethodException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        return clazz == AnvilMenu.class;
    }

    @SubscribeEvent
    public static void onGrindstonePlaceItem(GrindstoneEvent.OnPlaceItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();
        if (AffixHelper.hasTranquil(top) || AffixHelper.hasTranquil(bottom)) {
            event.setCanceled(true);
            return;
        }
        if (top.getItem() instanceof RingedAutumniumBroadswordItem
            && bottom.getItem() instanceof RingedAutumniumBroadswordItem) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty()) return;
        BladeAffixes affixes = AffixHelper.getBladeAffixes(weapon);
        if (affixes.chopper() <= 0) return;
        event.setAmount(event.getAmount() + 0.5f * affixes.chopper() + 0.5f);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDamageUndead(LivingIncomingDamageEvent event) {
        if (!event.getEntity().getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)) return;
        DamageSource source = event.getSource();
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty() || !(weapon.getItem() instanceof RingedAutumniumBroadswordItem)) return;
        event.setAmount(event.getAmount() * 2.0f);
    }

    @SubscribeEvent
    public static void onEnchantedEntityLoot(EnchantedEntityLootEvent event) {
        if (!(event.getDamageSource().getEntity() instanceof LivingEntity attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty()) return;
        BladeAffixes affixes = AffixHelper.getBladeAffixes(weapon);
        int bonus;
        if (event.getEnchantment().is(Enchantments.LOOTING)) {
            bonus = affixes.dispossessor();
        } else if (event.getEnchantment().is(ModEnchantments.BEHEADING_KEY)) {
            bonus = affixes.decapitator();
        } else {
            return;
        }
        if (bonus <= 0) return;
        event.setEnchantmentLevel(event.getEnchantmentLevel() + bonus);
    }
}
