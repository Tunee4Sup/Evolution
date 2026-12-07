package de.evolution.registry;

import de.evolution.Evolution;

import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Evolution.MOD_ID);

    public static final RegistryObject<Item> CRAFTER =
            ITEMS.register("crafter", () ->
                    new BlockItem(ModBlocks.CRAFTER.get(),
                            new Item.Properties().group(ItemGroup.REDSTONE))
            );
}