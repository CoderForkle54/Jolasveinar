package dev.sword_sparks.jolasveinar;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Jolasveinar.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Jolasveinar.MOD_ID, value = Dist.CLIENT)
public class JolasveinarClient {
    public JolasveinarClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        Jolasveinar.LOGGER.debug("Hi User, Jólasveinar client ready");
    }
}
