package de.evolution.blocks;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.entity.player.ServerPlayerEntity;
import de.evolution.container.CrafterContainer;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.NonNullList;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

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
            updateRecipePreview();

            if (world != null && !world.isRemote) {
                world.updateComparatorOutputLevel(
                        pos,
                        getBlockState().getBlock()
                );
            }
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {

        private int getPreferredSlot(ItemStack stack) {

            int firstEmpty = -1;
            int smallestStack = -1;
            int smallestCount = Integer.MAX_VALUE;

            for (int i = 0; i < 9; i++) {

                if (disabledSlots[i]) {
                    continue;
                }

                ItemStack current = inventory.getStackInSlot(i);

                // Ersten leeren Slot merken
                if (current.isEmpty()) {
                    if (firstEmpty == -1) {
                        firstEmpty = i;
                    }
                    continue;
                }

                // Kleinsten passenden Stapel suchen
                if (ItemStack.areItemsEqual(current, stack)
                        && ItemStack.areItemStackTagsEqual(current, stack)
                        && current.getCount() < current.getMaxStackSize()
                        && current.getCount() < smallestCount) {

                    smallestCount = current.getCount();
                    smallestStack = i;
                }
            }

            if (firstEmpty != -1) {
                return firstEmpty;
            }

            return smallestStack;
        }

        @Override
        public int getSlots() {
            return 9;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {

            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }

            int preferredSlot = getPreferredSlot(stack);

            if (slot != preferredSlot) {
                return stack;
            }

            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !disabledSlots[slot]
                    && slot == getPreferredSlot(stack)
                    && inventory.isItemValid(slot, stack);
        }
    };

    private LazyOptional<IItemHandler> inventoryCapability =
            LazyOptional.of(() -> automationHandler);

    private final CraftingInventory recipeInventory =
            new CraftingInventory(new Container(null, -1) {

                @Override
                public boolean canInteractWith(PlayerEntity player) {
                    return false;
                }

            }, 3, 3);

    private final ItemStackHandler previewInventory =
            new ItemStackHandler(1) {

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return false;
                }
            };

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
            updateRecipePreview();

            if (world != null && !world.isRemote) {
                world.updateComparatorOutputLevel(
                        pos,
                        getBlockState().getBlock()
                );
            }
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

    public IRecipe<CraftingInventory> getCurrentRecipe() {

        if (world == null) {
            return null;
        }

        // Crafter-Inventar in das Rezept-Raster übertragen
        for (int i = 0; i < 9; i++) {

            if (disabledSlots[i]) {
                recipeInventory.setInventorySlotContents(
                        i,
                        ItemStack.EMPTY
                );
            } else {
                recipeInventory.setInventorySlotContents(
                        i,
                        inventory.getStackInSlot(i).copy()
                );
            }
        }

        // Passendes Minecraft-Rezept suchen
        return world.getRecipeManager()
                .getRecipe(IRecipeType.CRAFTING, recipeInventory, world)
                .orElse(null);
    }
    public ItemStackHandler getPreviewInventory() {
        return previewInventory;
    }

    public void updateRecipePreview() {
        if (world == null || world.isRemote) {
            return;
        }

        IRecipe<CraftingInventory> recipe = getCurrentRecipe();

        ItemStack result = ItemStack.EMPTY;

        if (recipe != null) {
            result = recipe.getCraftingResult(recipeInventory).copy();
        }

        previewInventory.setStackInSlot(0, result);

        syncPreviewToViewers();
    }

    private void notifyUpdate() {
        if (world != null && !world.isRemote) {
            world.notifyBlockUpdate(
                    pos,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    public int getComparatorOutput() {
        int signal = 0;

        for (int i = 0; i < 9; i++) {
            if (disabledSlots[i]
                    || !inventory.getStackInSlot(i).isEmpty()) {
                signal++;
            }
        }

        return signal;
    }

    private void syncPreviewToViewers() {
        if (world == null || world.isRemote) {
            return;
        }

        for (PlayerEntity player : world.getPlayers()) {
            if (player instanceof ServerPlayerEntity) {
                if (player.openContainer instanceof CrafterContainer) {

                    CrafterContainer container =
                            (CrafterContainer) player.openContainer;

                    if (container.getTileEntity() == this) {
                        container.detectAndSendChanges();
                    }
                }
            }
        }
    }

    private ItemStack insertIntoFront(ItemStack stack, Direction facing) {

        BlockPos outputPos = pos.offset(facing);

        TileEntity outputTile = world.getTileEntity(outputPos);

        if (outputTile == null) {
            return stack;
        }

        IItemHandler outputHandler = outputTile
                .getCapability(
                        CapabilityItemHandler.ITEM_HANDLER_CAPABILITY,
                        facing.getOpposite()
                )
                .orElse(null);

        if (outputHandler == null) {
            return stack;
        }

        ItemStack remaining = stack.copy();

        for (int i = 0; i < outputHandler.getSlots(); i++) {

            if (remaining.isEmpty()) {
                break;
            }

            remaining = outputHandler.insertItem(i, remaining, false);
        }

        return remaining;
    }

    public void craftOnce() {

        if (world == null || world.isRemote) {
            return;
        }

        // Rezept suchen
        IRecipe<CraftingInventory> recipe = getCurrentRecipe();

        if (recipe == null) {
            return;
        }

        // Crafting-Ergebnis erstellen
        ItemStack result = recipe.getCraftingResult(recipeInventory).copy();

        if (result.isEmpty()) {
            return;
        }

        // Crafting-Textur einschalten
        world.setBlockState(
                pos,
                getBlockState().with(CrafterBlock.CRAFTING, true),
                3
        );

        // Textur nach 2 Spielticks zurücksetzen
        world.getPendingBlockTicks().scheduleTick(
                pos,
                getBlockState().getBlock(),
                2
        );

        // Verbleibende Items des Rezepts ermitteln
        NonNullList<ItemStack> remainingItems =
                recipe.getRemainingItems(recipeInventory);

        // Zutaten verbrauchen
        for (int i = 0; i < 9; i++) {

            if (disabledSlots[i]) {
                continue;
            }

            ItemStack ingredient = inventory.getStackInSlot(i);

            if (!ingredient.isEmpty()) {
                ingredient.shrink(1);
            }
        }

        // Ausgaberichtung bestimmen
        Direction facing = getBlockState()
                .get(CrafterBlock.FACING);

        double x = pos.getX() + 0.5 + facing.getXOffset() * 0.7;
        double y = pos.getY() + 0.5 + facing.getYOffset() * 0.7;
        double z = pos.getZ() + 0.5 + facing.getZOffset() * 0.7;

        double speed = 0.4;

        // Ergebnis zuerst in den Container einzufügen versuchen
        ItemStack remaining = insertIntoFront(result, facing);

        // Nicht eingefügtes Ergebnis auswerfen
        if (!remaining.isEmpty()) {

            ItemEntity output = new ItemEntity(
                    world, x, y, z, remaining
            );

            output.setMotion(
                    facing.getXOffset() * speed,
                    facing.getYOffset() * speed + 0.1,
                    facing.getZOffset() * speed
            );

            world.addEntity(output);
        }

        // Übrige Items (z. B. leere Eimer) ebenfalls ausgeben
        for (ItemStack leftover : remainingItems) {

            if (leftover.isEmpty()) {
                continue;
            }

            ItemStack leftoverRemaining =
                    insertIntoFront(leftover.copy(), facing);

            if (!leftoverRemaining.isEmpty()) {

                ItemEntity output = new ItemEntity(
                        world, x, y, z, leftoverRemaining
                );

                output.setMotion(
                        facing.getXOffset() * speed,
                        facing.getYOffset() * speed + 0.1,
                        facing.getZOffset() * speed
                );

                world.addEntity(output);
            }
        }

        // Vorschau aktualisieren
        updateRecipePreview();
    }
}
