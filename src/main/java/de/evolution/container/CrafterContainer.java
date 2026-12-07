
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
import net.minecraft.util.IIntArray;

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
        tileEntity.updateRecipePreview();

        // 3x3 Crafter-Inventar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {

                int slot = col + row * 3;

                this.addSlot(new SlotItemHandler(
                        tileEntity.getInventory(),
                        slot,
                        26 + col * 18,
                        17 + row * 18
                    )
                );
            }
        }

        // Ergebnisvorschau (nicht entnehmbar)
        this.addSlot(new SlotItemHandler(
                tileEntity.getPreviewInventory(),
                0,
                134,
                35
        ) {
            @Override
            public boolean canTakeStack(PlayerEntity player) {
                return false;
            }

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }
        });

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

        // Synchronisierung der neun deaktivierten Slots
        this.trackIntArray(new IIntArray() {

            @Override
            public int get(int index) {
                return tileEntity.isSlotDisabled(index) ? 1 : 0;
            }

            @Override
            public void set(int index, int value) {
                tileEntity.setSlotDisabled(index, value != 0);
            }

            @Override
            public int size() {
                return 9;
            }
        });
    }


    @Override
    public ItemStack slotClick(
            int slotId,
            int dragType,
            net.minecraft.inventory.container.ClickType clickType,
            PlayerEntity player) {

        if (slotId >= 0 && slotId < 9
                && clickType == net.minecraft.inventory.container.ClickType.PICKUP
                && dragType == 1
                && player.inventory.getItemStack().isEmpty()
                && tileEntity.getInventory().getStackInSlot(slotId).isEmpty()) {

            boolean disabled = tileEntity.isSlotDisabled(slotId);

            tileEntity.setSlotDisabled(slotId, !disabled);

            return ItemStack.EMPTY;
        }

        return super.slotClick(slotId, dragType, clickType, player);
    }

    public boolean isSlotDisabled(int slot) {
        return this.inventorySlots.get(slot) != null
                && this.inventorySlots.get(slot).getStack().isEmpty()
                && this.tileEntity.isSlotDisabled(slot);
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

    public CrafterTileEntity getTileEntity() {
        return tileEntity;
    }

}
