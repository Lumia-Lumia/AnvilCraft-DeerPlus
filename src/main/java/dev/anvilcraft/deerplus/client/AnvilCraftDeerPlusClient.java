package dev.anvilcraft.deerplus.client;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.client.model.AutumniumIonocraftModel;
import dev.anvilcraft.deerplus.init.AddonItems;
import dev.anvilcraft.deerplus.item.AutumniumIonocraftItem;
import dev.dubhe.anvilcraft.client.renderer.item.ItemSlotClipping;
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
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.Nullable;

@Mod(value = AnvilCraftDeerPlus.MOD_ID, dist = Dist.CLIENT)
public class AnvilCraftDeerPlusClient {
    @Nullable
    private static AutumniumIonocraftModel ionocraftModel;

    public AnvilCraftDeerPlusClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::registerClientExtensions);
        modBus.addListener(this::registerIonocraftLayer);
        modBus.addListener(this::bakeIonocraftModel);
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
                // 穿戴时使用内嵌的旧版飘升机背包模型，与 64×32 秋枫贴图匹配
                AutumniumIonocraftModel model = ionocraftModel;
                return model != null ? model : original;
            }
        }, AddonItems.AUTUMNIUM_GLIDER.get());
    }

    private void registerIonocraftLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
            AutumniumIonocraftModel.LAYER_LOCATION,
            AutumniumIonocraftModel::createBodyLayer
        );
    }

    private void bakeIonocraftModel(EntityRenderersEvent.AddLayers event) {
        ionocraftModel = new AutumniumIonocraftModel(
            event.getContext().bakeLayer(AutumniumIonocraftModel.LAYER_LOCATION)
        );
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
