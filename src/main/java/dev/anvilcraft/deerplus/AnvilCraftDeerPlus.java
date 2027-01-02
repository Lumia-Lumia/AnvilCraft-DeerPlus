package dev.anvilcraft.deerplus;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.deerplus.data.AddonDatagen;
import dev.anvilcraft.deerplus.init.AddonBlocks;
import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.init.AddonItemGroups;
import dev.anvilcraft.deerplus.init.AddonItems;
import dev.anvilcraft.deerplus.init.AddonOutcomeTypes;
import dev.anvilcraft.deerplus.init.AddonRecipeTypes;
import dev.anvilcraft.deerplus.init.ModCustomDataComponents;
import dev.anvilcraft.deerplus.init.ModRecipeSerializers;
import dev.anvilcraft.deerplus.network.AutumniumIonocraftFlyingPacket;
import dev.anvilcraft.deerplus.network.AutumniumSwingPacket;
import dev.anvilcraft.lib.v2.config.ConfigManager;
import dev.anvilcraft.lib.v2.registrum.Registrum;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(AnvilCraftDeerPlus.MOD_ID)
public class AnvilCraftDeerPlus {
    public static final String MOD_ID = "anvilcraft_deerplus";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final AddonConfig CONFIG = ConfigManager.register(AnvilCraftDeerPlus.MOD_ID, AddonConfig::new);
    public static final Registrum REGISTRUM = Registrum.create(MOD_ID);

    public AnvilCraftDeerPlus(IEventBus modEventBus, ModContainer modContainer) {
        AddonItemGroups.register(modEventBus);
        AddonComponents.register(modEventBus);
        ModCustomDataComponents.register(modEventBus);
        AddonRecipeTypes.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        AddonOutcomeTypes.register(modEventBus);
        modEventBus.addListener(this::registerPayloadHandlers);
        AddonBlocks.register();
        AddonItems.register();
        AddonDatagen.init();
    }

    private void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MOD_ID);
        registrar.playToServer(
            AutumniumSwingPacket.TYPE,
            AutumniumSwingPacket.STREAM_CODEC,
            (packet, ctx) -> ctx.enqueueWork(() -> packet.handleOnServer(ctx.player()))
        );
        registrar.playToClient(
            AutumniumIonocraftFlyingPacket.TYPE,
            AutumniumIonocraftFlyingPacket.STREAM_CODEC
        );
    }

    public static Identifier of(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
