package de.evolution.client;

import de.evolution.Evolution;
import de.evolution.registry.ModContainers;
import de.evolution.registry.ModEntities;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = Evolution.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientSetup {

    @SubscribeEvent
    public static void registerScreens(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.AXOLOTL, AxolotlRenderer::new);

        event.enqueueWork(() -> {
            ScreenManager.registerFactory(
                    ModContainers.CRAFTER.get(),
                    CrafterScreen::new
            );
        });
    }
}
