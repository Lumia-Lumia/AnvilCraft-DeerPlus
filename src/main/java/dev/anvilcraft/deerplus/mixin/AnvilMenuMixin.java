package dev.anvilcraft.deerplus.mixin;

import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 逐鹿词条：原版铁砧的附魔/操作费用归零与取物放行。
 */
@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
    protected AnvilMenuMixin(
        int containerId, Inventory playerInventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slotDefinition
    ) {
        super(null, containerId, playerInventory, access, slotDefinition);
    }

    @ModifyArg(
        method = "createResultInternal",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V"),
        index = 0
    )
    private int vyingZeroAnvilCost(int value) {
        if (AffixHelper.hasVying(this.inputSlots.getItem(0))) {
            return 0;
        }
        return value;
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void vyingBypassLevelCost(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
        ItemStack left = this.inputSlots.getItem(0);
        if (AffixHelper.hasVying(left) && hasStack) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getCost", at = @At("HEAD"), cancellable = true)
    private void vyingZeroDisplayCost(CallbackInfoReturnable<Integer> cir) {
        if (AffixHelper.hasVying(this.inputSlots.getItem(0))) {
            cir.setReturnValue(0);
        }
    }
}
