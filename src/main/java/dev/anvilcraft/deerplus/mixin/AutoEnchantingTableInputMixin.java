package dev.anvilcraft.deerplus.mixin;

import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.dubhe.anvilcraft.block.entity.AutoEnchantingTableBlockEntity;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 自动附魔台输入槽拒绝偏安物品。
 */
@Mixin(targets = "dev.dubhe.anvilcraft.block.entity.AutoEnchantingTableBlockEntity$1")
public abstract class AutoEnchantingTableInputMixin {
    @Inject(
        method = "isValid(ILnet/neoforged/neoforge/transfer/item/ItemResource;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void blockTranquilInput(int slot, ItemResource resource, CallbackInfoReturnable<Boolean> cir) {
        if (slot == AutoEnchantingTableBlockEntity.SLOT_INPUT && resource.has(AddonComponents.TRANQUIL)) {
            cir.setReturnValue(false);
        }
    }
}
