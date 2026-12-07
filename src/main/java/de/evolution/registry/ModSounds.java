package de.evolution.registry;

import de.evolution.Evolution;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(
                    ForgeRegistries.SOUND_EVENTS,
                    Evolution.MOD_ID
            );

    public static final RegistryObject<SoundEvent> CRAFTER_CRAFT =
            SOUND_EVENTS.register(
                    "block.crafter.craft",
                    () -> new SoundEvent(
                            new ResourceLocation(
                                    Evolution.MOD_ID,
                                    "block.crafter.craft"
                            )
                    )
            );

    public static final RegistryObject<SoundEvent> CRAFTER_FAIL =
            SOUND_EVENTS.register(
                    "block.crafter.fail",
                    () -> new SoundEvent(
                            new ResourceLocation(
                                    Evolution.MOD_ID,
                                    "block.crafter.fail"
                            )
                    )
            );

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}