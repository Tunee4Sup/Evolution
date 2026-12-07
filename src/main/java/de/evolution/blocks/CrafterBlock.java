
package de.evolution.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.BooleanProperty;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockReader;
import de.evolution.container.CrafterContainer;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraft.world.server.ServerWorld;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.ItemEntity;


public class CrafterBlock extends Block {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public static final BooleanProperty TRIGGERED =
            BooleanProperty.create("triggered");

    public static final BooleanProperty CRAFTING =
            BooleanProperty.create("crafting");

    public CrafterBlock() {
        super(Block.Properties.create(Material.ROCK)
                .hardnessAndResistance(1.5F,3.5F)
                .sound(SoundType.STONE));

        this.setDefaultState(this.stateContainer.getBaseState()
                .with(FACING, Direction.NORTH)
                .with(TRIGGERED, false)
                .with(CRAFTING, false));
    }

    @Override
    protected void fillStateContainer(
            StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, TRIGGERED, CRAFTING);
    }

    @Override
    public boolean hasComparatorInputOverride(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(
            BlockState state,
            World world,
            BlockPos pos
    ) {
        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof CrafterTileEntity) {
            return ((CrafterTileEntity) tile).getComparatorOutput();
        }

        return 0;
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState()
                .with(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new CrafterTileEntity();
    }

    @Override
    public ActionResultType onBlockActivated(
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            Hand hand,
            BlockRayTraceResult hit) {
        if (world.isRemote) {
            return ActionResultType.SUCCESS;
        }

        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof CrafterTileEntity) {

            NetworkHooks.openGui(
                    (ServerPlayerEntity) player,
                    new SimpleNamedContainerProvider(
                            (windowId, playerInventory, serverPlayer) ->
                                    new CrafterContainer(
                                            windowId,
                                            playerInventory,
                                            (CrafterTileEntity) tile
                                    ),
                            new TranslationTextComponent("container.evolution.crafter")
                    ),
                    pos
            );
        }

        return ActionResultType.CONSUME;
    }

    @Override
    public void neighborChanged(
            BlockState state,
            World world,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean isMoving) {

        if (world.isRemote) {
            return;
        }

        boolean powered = world.isBlockPowered(pos);
        boolean triggered = state.get(TRIGGERED);

        if (powered && !triggered) {

            world.setBlockState(
                    pos,
                    state.with(TRIGGERED, true),
                    3
            );

            world.getPendingBlockTicks().scheduleTick(
                    pos,
                    this,
                    4
            );

        } else if (!powered && triggered) {

            world.setBlockState(
                    pos,
                    state.with(TRIGGERED, false),
                    3
            );
        }
    }

    @Override
    public void onReplaced(
            BlockState state,
            World world,
            BlockPos pos,
            BlockState newState,
            boolean isMoving) {

        // Nur droppen, wenn der Block tatsächlich ersetzt wird
        // und nicht nur seine Eigenschaften geändert werden.
        if (state.getBlock() != newState.getBlock()) {

            TileEntity tile = world.getTileEntity(pos);

            if (!world.isRemote && tile instanceof CrafterTileEntity) {

                CrafterTileEntity crafter = (CrafterTileEntity) tile;

                for (int i = 0; i < crafter.getInventory().getSlots(); i++) {

                    ItemStack stack =
                            crafter.getInventory().getStackInSlot(i);

                    if (!stack.isEmpty()) {

                        ItemEntity item = new ItemEntity(
                                world,
                                pos.getX() + 0.5,
                                pos.getY() + 0.5,
                                pos.getZ() + 0.5,
                                stack.copy()
                        );

                        world.addEntity(item);

                        // Verhindert doppelte Drops
                        crafter.getInventory().setStackInSlot(
                                i,
                                ItemStack.EMPTY
                        );
                    }
                }
            }
        }

        super.onReplaced(state, world, pos, newState, isMoving);
    }

    @Override
    public void tick(
            BlockState state,
            ServerWorld world,
            BlockPos pos,
            Random random) {

        if (state.get(CRAFTING)) {

            world.setBlockState(
                    pos,
                    state.with(CRAFTING, false),
                    3
            );

        } else {

            TileEntity tile = world.getTileEntity(pos);

            if (tile instanceof CrafterTileEntity) {
                ((CrafterTileEntity) tile).craftOnce();
            }
        }
    }

}