package de.evolution.registry;
import de.evolution.blocks.CrafterBlock;

import de.evolution.Evolution;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Evolution.MOD_ID);

    public static final RegistryObject<Block> CRAFTER =
            BLOCKS.register("crafter", () ->
                    new CrafterBlock()
            );
}