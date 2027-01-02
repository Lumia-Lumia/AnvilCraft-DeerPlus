package dev.anvilcraft.deerplus.mixin;

import dev.anvilcraft.deerplus.item.AutumniumResonatorItem;
import dev.dubhe.anvilcraft.item.tool.ResonatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 秋枫共振器：无法通过 Alt 打开形态切换轮盘（只有共振器形态，无需切换）。
 */
@Mixin(targets = "dev.dubhe.anvilcraft.client.event.WheelLifecycleEventListener")
public abstract class WheelLifecycleEventListenerMixin {
    /**
     * 注入在真正打开轮盘之前，而不是每个客户端 tick 的方法头，减少空手/持有其他物品时的检查开销。
     */
    @Inject(
        method = "openResonatorWheel",
        at = @At(
            value = "INVOKE",
            target = "Ldev/anvilcraft/lib/v2/wheel/client/input/WheelScreenController;onHoldKeyPressed(Ldev/anvilcraft/lib/v2/wheel/api/WheelMenuModel;)V"
        ),
        cancellable = true
    )
    private static void preventAutumniumResonatorWheel(long gameTime, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ResonatorItem)) {
            stack = player.getOffhandItem();
        }
        if (stack.getItem() instanceof AutumniumResonatorItem) {
            ci.cancel();
        }
    }
}
