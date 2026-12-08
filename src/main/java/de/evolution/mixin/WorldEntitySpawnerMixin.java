package de.evolution.mixin;

import com.google.common.collect.ImmutableList;
import de.evolution.entity.AxolotlEntity;
import de.evolution.registry.ModEntities;
import net.minecraft.entity.EntityClassification;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.spawner.WorldEntitySpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(WorldEntitySpawner.class)
public abstract class WorldEntitySpawnerMixin {
    // Forge 33 consults PotentialSpawns during selection, but rechecks this list before spawning.
    @Inject(method = "func_241463_a_", at = @At("RETURN"), cancellable = true)
    private static void evolution$addAxolotls(ServerWorld world, StructureManager structures, ChunkGenerator generator,
            EntityClassification group, BlockPos pos, Biome biome, CallbackInfoReturnable<List<MobSpawnInfo.Spawners>> result) {
        if (group == EntityClassification.WATER_CREATURE && AxolotlEntity.isHabitat(world, pos)) {
            result.setReturnValue(ImmutableList.<MobSpawnInfo.Spawners>builder()
                    .addAll(result.getReturnValue()).add(ModEntities.AXOLOTL_GROUP).build());
        }
    }
}
