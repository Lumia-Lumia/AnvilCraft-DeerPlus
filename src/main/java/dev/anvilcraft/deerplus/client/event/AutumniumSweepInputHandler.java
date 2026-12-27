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
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 真实横扫（挥空/点方块）客户端输入处理。
 *
 * <p>攻击蓄力必须在按键触发瞬间判定：该事件先于原版重置攻击冷却执行，
 * 而 {@code PlayerInteractEvent.LeftClickEmpty} 在重置后触发，届时蓄力已归零。</p>
 */
@EventBusSubscriber(modid = AnvilCraftDeerPlus.MOD_ID, value = Dist.CLIENT)
public final class AutumniumSweepInputHandler {
    private AutumniumSweepInputHandler() {
    }

    @SubscribeEvent
    public static void onAttackInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        if (!(player.getMainHandItem().getItem() instanceof RingedAutumniumBroadswordItem)) return;
        float attackStrengthScale = player.getAttackStrengthScale(0.5F);
        if (attackStrengthScale < 0.9F) return;
        if (minecraft.hitResult == null || minecraft.hitResult.getType() == HitResult.Type.ENTITY) return;
        PacketDistributor.sendToServer(new AutumniumSwingPacket(attackStrengthScale));
    }
}
