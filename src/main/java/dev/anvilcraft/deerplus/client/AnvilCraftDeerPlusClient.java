package dev.anvilcraft.deerplus.client;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.init.AddonItems;
import dev.anvilcraft.deerplus.item.AutumniumIonocraftItem;
import dev.dubhe.anvilcraft.client.renderer.entity.model.EquipmentModels;
import dev.dubhe.anvilcraft.client.renderer.item.ItemSlotClipping;
import dev.dubhe.anvilcraft.init.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = AnvilCraftDeerPlus.MOD_ID, dist = Dist.CLIENT)
public class AnvilCraftDeerPlusClient {
    public AnvilCraftDeerPlusClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::registerClientExtensions);
        // 物品栏渲染裁切：注册需延迟到物品注册完成后（FMLClientSetupEvent），
        // 否则 ItemEntry.get() 在 mod 构造阶段尚未绑定会抛 unbound 异常。
        modBus.addListener(this::registerItemSlotClipping);
    }

    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(
                LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original
            ) {
                // 穿戴时复用飘升机背包的独立模型（EquipmentModels 按物品注册名索引）
                return EquipmentModels.get(new ItemStack(ModItems.IONOCRAFT_BACKPACK.get()), original);
            }
        }, AddonItems.AUTUMNIUM_GLIDER.get());
    }

    private void registerItemSlotClipping(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemSlotClipping.register(
                AddonItems.AUTUMNIUM_RESONATOR.get(),
                AddonItems.AUTUMNIUM_RING_BLADE_3.get(),
                AddonItems.AUTUMNIUM_RING_BLADE_5.get(),
                AddonItems.AUTUMNIUM_RING_BLADE_7.get(),
                AddonItems.AUTUMNIUM_RING_BLADE_9.get()
            );
            ItemProperties.register(
                AddonItems.AUTUMNIUM_GLIDER.get(),
                ResourceLocation.withDefaultNamespace("broken"),
                (stack, level, entity, seed) -> AutumniumIonocraftItem.isBroken(stack) ? 1.0F : 0.0F
            );
        });
    }
}
