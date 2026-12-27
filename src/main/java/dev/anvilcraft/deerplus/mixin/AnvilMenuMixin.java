package dev.anvilcraft.deerplus.mixin;

import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 逐鹿词条：原版铁砧的附魔/操作费用归零与取物放行。
 *
 * <p>九环刀合并、偏安拦截、REPAIR_COST 保持与免经验已改为事件处理
 * （见 {@code AddonAffixEvents}）。这里只保留没有公开事件可替代的原版费用状态处理；
 * AnvilCraft 特殊铁砧的费用显示也通过 {@code getCost} 注入统一归零。</p>
 */
@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
    protected AnvilMenuMixin(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(null, containerId, playerInventory, access);
    }

    /**
     * 逐鹿：把原版 createResult 中的 cost.set 参数改写为 0，避免 40 级上限并让费用状态保持 0。
     */
    @ModifyArg(
        method = "createResult",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V"),
        index = 0
    )
    private int vyingZeroAnvilCost(int value) {
        if (AffixHelper.hasVying(this.inputSlots.getItem(0))) {
            return 0;
        }
        return value;
    }

    /**
     * 逐鹿：原版 mayPickup 要求费用大于 0；费用归零后需要放行取物。
     */
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void vyingBypassLevelCost(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
        ItemStack left = this.inputSlots.getItem(0);
        if (AffixHelper.hasVying(left) && hasStack) {
            cir.setReturnValue(true);
        }
    }

    /**
     * 逐鹿：铁砧费用显示为 0。覆盖原版及 AnvilCraft 特殊铁砧界面读取费用的入口。
     */
    @Inject(method = "getCost", at = @At("HEAD"), cancellable = true)
    private void vyingZeroDisplayCost(CallbackInfoReturnable<Integer> cir) {
        if (AffixHelper.hasVying(this.inputSlots.getItem(0))) {
            cir.setReturnValue(0);
        }
    }
}
