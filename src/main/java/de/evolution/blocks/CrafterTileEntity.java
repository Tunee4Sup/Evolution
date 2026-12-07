package de.evolution.blocks;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;

public class CrafterTileEntity extends TileEntity {

    private final boolean[] disabledSlots = new boolean[9];

    private final ItemStackHandler inventory = new ItemStackHandler(9) {

        @Override
        public boolean isItemValid(int slot, net.minecraft.item.ItemStack stack) {
            return !disabledSlots[slot];
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    private LazyOptional<IItemHandler> inventoryCapability =
            LazyOptional.of(() -> inventory);

    public CrafterTileEntity() {
        super(de.evolution.registry.ModTileEntities.CRAFTER.get());
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isSlotDisabled(int slot) {
        return disabledSlots[slot];
    }

    public void setSlotDisabled(int slot, boolean disabled) {
        if (slot >= 0 && slot < 9) {
            disabledSlots[slot] = disabled;
            markDirty();
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> cap,
            Direction side) {

        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return inventoryCapability.cast();
        }

        return super.getCapability(cap, side);
    }

    @Override
    public CompoundNBT write(CompoundNBT compound) {
        super.write(compound);

        compound.put("Inventory", inventory.serializeNBT());

        byte[] disabled = new byte[9];

        for (int i = 0; i < 9; i++) {
            disabled[i] = (byte) (disabledSlots[i] ? 1 : 0);
        }

        compound.putByteArray("DisabledSlots", disabled);

        return compound;
    }

    @Override
    public void func_230337_a_(
            net.minecraft.block.BlockState state,
            CompoundNBT compound) {

        super.func_230337_a_(state, compound);

        if (compound.contains("Inventory")) {
            inventory.deserializeNBT(compound.getCompound("Inventory"));
        }

        byte[] disabled = compound.getByteArray("DisabledSlots");

        for (int i = 0; i < Math.min(disabled.length, 9); i++) {
            disabledSlots[i] = disabled[i] != 0;
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
    }
}
