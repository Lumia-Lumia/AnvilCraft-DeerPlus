package dev.anvilcraft.deerplus.client;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.client.model.AutumniumIonocraftModel;
import dev.anvilcraft.deerplus.init.AddonItems;
import dev.anvilcraft.deerplus.network.AutumniumIonocraftFlyingPacket;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

@Mod(value = AnvilCraftDeerPlus.MOD_ID, dist = Dist.CLIENT)
public class AnvilCraftDeerPlusClient {
    private static final Identifier IONOCRAFT_TEXTURE = AnvilCraftDeerPlus.of(
        "textures/entity/equipment/autumnium_ionocraft.png"
    );

    @Nullable
    private static AutumniumIonocraftModel ionocraftModel;

    public AnvilCraftDeerPlusClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::registerClientExtensions);
        modBus.addListener(this::registerIonocraftLayer);
        modBus.addListener(this::bakeIonocraftModel);
        modBus.addListener(this::registerClientPayloadHandlers);
    }

    private void registerClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(
            AutumniumIonocraftFlyingPacket.TYPE,
            (packet, ctx) -> ctx.enqueueWork(() -> packet.handleOnClient(ctx.player()))
        );
    }

    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public Model<?> getHumanoidArmorModel(
                ItemStack stack, EquipmentClientInfo.LayerType layerType, Model original
            ) {
                AutumniumIonocraftModel model = ionocraftModel;
                return model != null ? model : original;
            }

            @Override
            public Identifier getArmorTexture(
                ItemStack stack,
                EquipmentClientInfo.LayerType type,
                EquipmentClientInfo.Layer layer,
                Identifier defaultTexture
            ) {
                return IONOCRAFT_TEXTURE;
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
}
