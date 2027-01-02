package dev.anvilcraft.deerplus.client.event;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.deerplus.network.AutumniumSwingPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * 真实横扫（挥空/点方块）客户端输入处理。
 *
 * <p>攻击蓄力必须在按键触发瞬间判定：该事件先于原版重置攻击冷却执行，
 * 而 {@code PlayerInteractEvent.LeftClickEmpty} 在重置后触发，届时蓄力已归零。</p>
 *
 * <p>按住攻击键挖掘时，原版 {@code Minecraft.continueAttack} 会每刻重新触发该输入事件；
 * 这里以攻击键按下状态去重，每次按下只在首次事件判定并发包，避免横扫持续触发。</p>
 *
 * <p>挥空横扫同样消耗攻击冷却，防止连续点击绕过冷却。</p>
 */
@EventBusSubscriber(modid = AnvilCraftDeerPlus.MOD_ID, value = Dist.CLIENT)
public final class AutumniumSweepInputHandler {
    private static boolean attackPressHandled;

    private AutumniumSweepInputHandler() {
    }

    @SubscribeEvent
    public static void onAttackInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        if (attackPressHandled) return;
        attackPressHandled = true;
        if (!(player.getMainHandItem().getItem() instanceof RingedAutumniumBroadswordItem)) return;
        float attackStrengthScale = player.getAttackStrengthScale(0.5F);
        if (attackStrengthScale < 0.9F) return;
        if (minecraft.hitResult == null || minecraft.hitResult.getType() == HitResult.Type.ENTITY) return;
        ClientPacketDistributor.sendToServer(new AutumniumSwingPacket(attackStrengthScale));
        player.resetAttackStrengthTicker();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.options.keyAttack.isDown()) {
            attackPressHandled = false;
        }
    }
}
