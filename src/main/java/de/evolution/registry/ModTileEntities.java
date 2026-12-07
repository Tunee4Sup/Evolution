package de.evolution.registry;

import de.evolution.Evolution;
import de.evolution.blocks.CrafterTileEntity;

import net.minecraft.tileentity.TileEntityType;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModTileEntities {

    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.TILE_ENTITIES,
                    Evolution.MOD_ID
            );

    public static final RegistryObject<TileEntityType<CrafterTileEntity>> CRAFTER =
            TILE_ENTITIES.register("crafter", () ->
                    TileEntityType.Builder.create(
                            CrafterTileEntity::new,
                            ModBlocks.CRAFTER.get()
                    ).build(null)
            );
}
