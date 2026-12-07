
package de.evolution.container;

import de.evolution.blocks.CrafterTileEntity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.network.PacketBuffer;
import de.evolution.registry.ModContainers;
import net.minecraftforge.items.SlotItemHandler;

public class CrafterContainer extends Container {

    private final CrafterTileEntity tileEntity;
    private final World world;
    private final BlockPos pos;


    public CrafterContainer(
            int windowId,
            PlayerInventory playerInventory,
            PacketBuffer data) {

        this(windowId, playerInventory,
                (CrafterTileEntity) playerInventory.player.world.getTileEntity(
                        data.readBlockPos()
                ));
    }

    public CrafterContainer(
            int windowId,
            PlayerInventory playerInventory,
            CrafterTileEntity tileEntity) {

        super(ModContainers.CRAFTER.get(), windowId);

        this.tileEntity = tileEntity;
        this.world = playerInventory.player.world;
        this.pos = tileEntity.getPos();

        // 3x3 Crafter-Inventar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {

                int slot = col + row * 3;

                this.addSlot(new SlotItemHandler(
                        tileEntity.getInventory(),
                        slot,
                        62 + col * 18,
                        17 + row * 18
                ) {
                    @Override
                    public boolean isEnabled() {
                        return !tileEntity.isSlotDisabled(this.getSlotIndex());
                    }
                });
            }
        }

        // Spielerinventar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        8 + col * 18,
                        84 + row * 18
                ));
            }
        }

        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(
                    playerInventory,
                    col,
                    8 + col * 18,
                    142
            ));
        }
    }


    @Override
    public boolean canInteractWith(PlayerEntity player) {
        return isWithinUsableDistance(
                IWorldPosCallable.of(world, pos),
                player,
                de.evolution.registry.ModBlocks.CRAFTER.get()
        );
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity player, int index) {
        return ItemStack.EMPTY;
    }
}
