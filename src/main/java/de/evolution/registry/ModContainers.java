
package de.evolution.registry;

import de.evolution.Evolution;
import de.evolution.container.CrafterContainer;

import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModContainers {

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(
                    ForgeRegistries.CONTAINERS,
                    Evolution.MOD_ID
            );

    public static final RegistryObject<ContainerType<CrafterContainer>> CRAFTER =
            CONTAINERS.register("crafter", () ->
                    IForgeContainerType.create(CrafterContainer::new)
            );
}
