package de.evolution.item;

import de.evolution.registry.ModEntities;
import net.minecraft.entity.SpawnReason;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class AxolotlBucketItem extends BucketItem {
    public AxolotlBucketItem(Properties properties) {
        super(Fluids.WATER, properties);
    }

    @Override
    public void onLiquidPlaced(World world, ItemStack bucket, BlockPos pos) {
        if (world instanceof ServerWorld) {
            ModEntities.AXOLOTL.spawn((ServerWorld) world, bucket, null, pos, SpawnReason.BUCKET, true, false);
        }
    }
}
