package de.evolution.registry;

import de.evolution.Evolution;
import de.evolution.entity.AxolotlEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.GlobalEntityTypeAttributes;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, Evolution.MOD_ID);

    // SpawnEggItem needs the actual type during item registration in Forge 33.
    public static final EntityType<AxolotlEntity> AXOLOTL = EntityType.Builder
            .<AxolotlEntity>create(AxolotlEntity::new, EntityClassification.WATER_CREATURE)
            .size(0.75F, 0.42F).build("evolution:axolotl");
    public static final MobSpawnInfo.Spawners AXOLOTL_GROUP = new MobSpawnInfo.Spawners(AXOLOTL, 5, 1, 3);

    static {
        TYPES.register("axolotl", () -> AXOLOTL);
    }

    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            GlobalEntityTypeAttributes.put(AXOLOTL, AxolotlEntity.attributes().func_233813_a_());
            EntitySpawnPlacementRegistry.register(AXOLOTL, EntitySpawnPlacementRegistry.PlacementType.IN_WATER,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (type, world, reason, pos, random) ->
                            AxolotlEntity.isHabitat(world.getWorld(), pos));
        });
    }
}
