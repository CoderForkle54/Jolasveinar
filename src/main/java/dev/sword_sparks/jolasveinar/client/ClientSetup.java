package dev.sword_sparks.jolasveinar.client;

import dev.sword_sparks.jolasveinar.Jolasveinar;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientSetup {
    private ClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ClientSetup::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        Jolasveinar.LOGGER.debug("Jólasveinar client setup");
    }
}
