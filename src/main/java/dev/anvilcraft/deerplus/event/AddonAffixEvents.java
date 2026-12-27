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
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 词条效果与附魔台/铁砧/砂轮交互事件监听器。
 *
 * <ul>
 *     <li>偏安：无法附魔、祛魔或在铁砧/砂轮中操作；</li>
 *     <li>逐鹿：附魔台与铁砧免经验、铁砧不增加 REPAIR_COST、提升稀有掉落；</li>
 *     <li>破竹：攻击伤害加成；</li>
 *     <li>枭首/豪夺：提供等效的 Beheading/Looting 附魔等级；</li>
 *     <li>真实横扫：满蓄力命中/挥空均触发。</li>
 * </ul>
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

    /**
     * 逐鹿：附魔台附魔和铁砧取物不扣除经验等级。
     *
     * <p>附魔台的等级门槛由 {@code EnchantmentMenuMixin} 放行，普通铁砧的费用由
     * {@code AnvilMenuMixin} 归零；这里只兜底真正发生的扣费，尤其是重写
     * {@code createResult} 并直接扣等级的自定义铁砧。</p>
     */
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

    /**
     * 逐鹿：部分自定义铁砧（如 TofusThinking 的豆腐铁砧）直接按经验点扣费，而不是修改等级。
     * 在这些铁砧界面中取消负向经验点变化，保证逐鹿的免经验效果同样生效。
     *
     * <p>{@code AnvilMenuMixin} 的 cost 归零覆盖不到重写 {@code createResult} 的菜单，
     * 因此这条经验点兜底不能由该 mixin 替代。</p>
     */
    @SubscribeEvent
    public static void onPlayerXpChange(PlayerXpEvent.XpChange event) {
        if (event.getAmount() >= 0) return;
        Player player = event.getEntity();
        if (player.containerMenu instanceof AnvilMenu menu
            && AffixHelper.hasVying(menu.getSlot(0).getItem())) {
            event.setCanceled(true);
        }
    }

    /**
     * 偏安物品禁止在铁砧中操作；两把九环刀在使用原版计算流程的普通铁砧（含便携铁砧）中合并为一把。
     *
     * <p>任何重写了 {@code createResult} 的自定义铁砧（包括 AnvilCraft 的余烬/浮霜/皇家/超脱铁砧，
     * 以及其他模组新增的铁砧）保留自身的计算规则，不被本事件覆盖。</p>
     */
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
        event.setCost(0);
        event.setMaterialCost(0);
    }

    /**
     * 逐鹿：取走铁砧产物时保持 REPAIR_COST 不增加。
     *
     * <p>在玩家取走产物时用 NeoForge 的 {@link AnvilRepairEvent} 还原 REPAIR_COST，
     * 避免依赖 AnvilCraft 内部 {@code AnvilMenuResult} 的私有计算流程。
     * 普通铁砧（使用原版 {@code createResult}）的九环刀合并会主动清零 REPAIR_COST，此处不覆盖。
     * 自动附魔台内部直接调用 {@code RoyalAnvilMenu.RESULT} 且不触发铁砧取物事件，
     * 因此该路径不在此处理。</p>
     */
    @SubscribeEvent
    public static void onAnvilRepair(AnvilRepairEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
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
     * 菜单是否使用原版 {@code AnvilMenu#createResult} 计算流程。
     *
     * <p>旧版本用四个 AnvilCraft 特殊铁砧类做白名单排除；改为检查方法实际声明类后，
     * 其他模组或未来新增的自定义铁砧只要重写了 {@code createResult}，就不会被九环刀合并事件覆盖。</p>
     */
    private static boolean usesVanillaAnvilCalculation(AbstractContainerMenu menu) {
        if (!(menu instanceof AnvilMenu)) return false;
        try {
            return menu.getClass().getMethod("createResult").getDeclaringClass() == AnvilMenu.class;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    /**
     * 偏安物品无法被砂轮祛魔/合成修复；两把大环刀无法在砂轮中合成修复。
     */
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

    /**
     * 破竹：主手武器持有破竹词条时，为玩家造成的伤害附加锋利等值的加伤。
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        // 仅玩家武器近战伤害触发词条（排除爆炸/魔法等间接伤害）
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty()) return;
        BladeAffixes affixes = AffixHelper.getBladeAffixes(weapon);
        if (affixes.chopper() <= 0) return;
        // 原版锋利公式：0.5 + 0.5 * level
        event.setAmount(event.getAmount() + 0.5f * affixes.chopper() + 0.5f);
    }

    /**
     * 大环刀特性：所有秋枫大环刀对亡灵生物（僵尸/骷髅/凋灵等）造成的伤害翻倍。
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDamageUndead(LivingIncomingDamageEvent event) {
        if (!event.getEntity().getType().is(EntityTypeTags.UNDEAD)) return;
        DamageSource source = event.getSource();
        // 仅玩家武器近战伤害触发（排除爆炸/魔法等间接伤害）
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker)) return;
        ItemStack weapon = attacker.getMainHandItem();
        // 与真实横扫口径一致：仅本 mod 大环刀物品（instanceof）触发，外部加标签物品不继承
        if (weapon.isEmpty() || !(weapon.getItem() instanceof RingedAutumniumBroadswordItem)) return;
        event.setAmount(event.getAmount() * 2.0f);
    }

    /**
     * 枭首/豪夺：把词条等级作为有效的 Beheading/Looting 等级参与实体的战利品计算，
     * 让 AnvilCraft 的头颅掉落表和原版 Looting 逻辑自行决定收益。
     */
    @SubscribeEvent
    public static void onEnchantedEntityLoot(EnchantedEntityLootEvent event) {
        if (!(event.getAttacker() instanceof LivingEntity attacker)) return;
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
