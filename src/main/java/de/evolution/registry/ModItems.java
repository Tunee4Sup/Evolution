package de.evolution.registry;

import de.evolution.Evolution;
import de.evolution.item.AxolotlBucketItem;
import net.minecraft.item.SpawnEggItem;

import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Evolution.MOD_ID);

    public static final RegistryObject<Item> AXOLOTL_BUCKET = ITEMS.register("axolotl_bucket",
            () -> new AxolotlBucketItem(new Item.Properties().maxStackSize(1).group(ItemGroup.MISC)));
    public static final RegistryObject<Item> AXOLOTL_SPAWN_EGG = ITEMS.register("axolotl_spawn_egg",
            () -> new SpawnEggItem(ModEntities.AXOLOTL, 0xFBC1E3, 0xA62D74, new Item.Properties().group(ItemGroup.MISC)));

    public static final RegistryObject<Item> CRAFTER =
            ITEMS.register("crafter", () ->
                    new BlockItem(ModBlocks.CRAFTER.get(),
                            new Item.Properties().group(ItemGroup.REDSTONE))
            );
}
