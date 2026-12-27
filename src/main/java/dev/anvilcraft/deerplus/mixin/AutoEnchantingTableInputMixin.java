package dev.anvilcraft.deerplus.mixin;

import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.dubhe.anvilcraft.block.entity.AutoEnchantingTableBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 自动附魔台输入槽拒绝偏安物品。
 *
 * <p>目标是 1.6.0 中 {@link AutoEnchantingTableBlockEntity} 内部的 {@code ItemStackHandler}
 * 匿名子类：GUI 槽位（{@code SlotItemHandler.mayPlace}）和自动化 capability 的
 * {@code insertItem} 都经过这个 {@code isItemValid}，因此可以同时禁止手动放入和漏斗/管道输入。
 * 逐鹿物品不做额外处理，保持自动附魔台原有行为。</p>
 */
@Mixin(targets = "dev.dubhe.anvilcraft.block.entity.AutoEnchantingTableBlockEntity$1")
public abstract class AutoEnchantingTableInputMixin {
    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true)
    private void blockTranquilInput(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot == AutoEnchantingTableBlockEntity.SLOT_INPUT && AffixHelper.hasTranquil(stack)) {
            cir.setReturnValue(false);
        }
    }
}
