package dev.anvilcraft.deerplus.item;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.init.AddonTiers;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.network.AutumniumIonocraftFlyingPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 秋枫飘升翼。
 *
 * <p>持有词条「偏安」。穿在身上时提供 +4 护甲，并像飘升机背包一样为玩家启用创造飞行。
 * 飞行时每秒消耗 1 点耐久；耐久降到 1 时失效并显示损毁纹理（类似鞘翅），
 * 但损耗会在耐久 1 处停止，不会真正损坏消失。</p>
 */
public class AutumniumIonocraftItem extends Item {
    private static final Identifier CREATIVE_FLIGHT_ID = AnvilCraftDeerPlus.of("creative_flight");
    private static final AttributeModifier CREATIVE_FLIGHT = new AttributeModifier(
        CREATIVE_FLIGHT_ID, 1, AttributeModifier.Operation.ADD_VALUE
    );

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID, AnvilCraftDeerPlus.of("autumnium_ionocraft")
    );

    private static final ArmorMaterial AUTUMNIUM_MATERIAL = new ArmorMaterial(
        27,
        Map.of(ArmorType.CHESTPLATE, 4),
        0,
        SoundEvents.ARMOR_EQUIP_IRON,
        0.0f,
        0.0f,
        AddonTiers.AUTUMNIUM.repairItems(),
        EQUIPMENT_ASSET
    );

    public AutumniumIonocraftItem(Properties properties) {
        super(
            properties
                .durability(432)
                .attributes(AUTUMNIUM_MATERIAL.createAttributes(ArmorType.CHESTPLATE))
                .component(
                    DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.CHEST)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                        .setAsset(EQUIPMENT_ASSET)
                        .build()
                )
                .component(AddonComponents.TRANQUIL, Unit.INSTANCE)
        );
    }

    /** 飘升机是否已损坏（耐久降到 1），此时飞行失效并显示损毁纹理 */
    public static boolean isBroken(ItemStack stack) {
        return stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        AffixHelper.absorbEnchantments(stack);
        if (entity instanceof Player player) {
            tickFlight(stack, level, player);
        }
    }

    private static void tickFlight(ItemStack stack, ServerLevel level, Player player) {
        boolean equipped = player.getItemBySlot(EquipmentSlot.CHEST) == stack;
        if (!equipped) return;
        boolean canFly = !isBroken(stack)
            && !player.isCreative()
            && !player.isSpectator();

        AttributeInstance instance = player.getAttributes().getInstance(NeoForgeMod.CREATIVE_FLIGHT);
        if (canFly) {
            if (instance != null && !instance.hasModifier(CREATIVE_FLIGHT_ID)) {
                instance.addTransientModifier(CREATIVE_FLIGHT);
            }
            if (player.getAbilities().flying && level.getGameTime() % 20 == 0) {
                stack.hurtAndBreak(1, player, EquipmentSlot.CHEST);
            }
        } else if (instance != null && instance.hasModifier(CREATIVE_FLIGHT_ID)) {
            instance.removeModifier(CREATIVE_FLIGHT);
        }
    }

    /** 服务端：追踪玩家飘升机飞行状态，变化时广播到周边客户端（供排气粒子判断） */
    private static final Set<UUID> FLYING_PLAYERS = new HashSet<>();

    public static void playerTick(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean nowFlying = !chest.isEmpty()
            && chest.getItem() instanceof AutumniumIonocraftItem
            && !isBroken(chest)
            && player.getAbilities().flying
            && !player.isCreative()
            && !player.isSpectator();
        boolean changed = nowFlying
            ? FLYING_PLAYERS.add(player.getUUID())
            : FLYING_PLAYERS.remove(player.getUUID());
        if (changed) {
            PacketDistributor.sendToPlayersTrackingEntity(
                player,
                new AutumniumIonocraftFlyingPacket(player.getId(), nowFlying)
            );
        }
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<ItemStack> onBroken) {
        // 损耗在耐久 1 处停止，飘升机不会真正损坏消失
        int remaining = stack.getMaxDamage() - 1 - stack.getDamageValue();
        if (remaining <= 0) return 0;
        return Math.min(amount, remaining);
    }
}
