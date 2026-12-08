package de.evolution;

import de.evolution.registry.ModContainers;
import de.evolution.registry.ModBlocks;
import de.evolution.registry.ModItems;
import de.evolution.registry.ModEntities;
import de.evolution.registry.ModTileEntities;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import de.evolution.registry.ModSounds;

@Mod(Evolution.MOD_ID)
public class Evolution {

    public static final String MOD_ID = "evolution";

    public Evolution() {
        ModEntities.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ModEntities::setup);

        ModBlocks.BLOCKS.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        ModItems.ITEMS.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        ModTileEntities.TILE_ENTITIES.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        ModContainers.CONTAINERS.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        ModSounds.SOUND_EVENTS.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        System.out.println("Minecraft Evolution wurde geladen!");
    }
}
