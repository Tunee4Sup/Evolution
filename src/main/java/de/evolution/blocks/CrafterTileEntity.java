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
        }
    };

    private LazyOptional<IItemHandler> inventoryCapability =
            LazyOptional.of(() -> inventory);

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

        world.setBlockState(
                pos,
                getBlockState().with(CrafterBlock.CRAFTING, true),
                3
        );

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

                if (ingredient.isEmpty()) {
                    inventory.setStackInSlot(i, remainingItems.get(i).copy());
                }
            }
        }

        // Ergebnis vor dem Crafter auswerfen
        Direction facing = getBlockState()
                .get(CrafterBlock.FACING);

        double x = pos.getX() + 0.5 + facing.getXOffset() * 0.7;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5 + facing.getZOffset() * 0.7;

        ItemEntity output = new ItemEntity(world, x, y, z, result);

        output.setMotion(
                facing.getXOffset() * 0.2,
                0.1,
                facing.getZOffset() * 0.2
        );

        world.addEntity(output);

        // Vorschau aktualisieren
        updateRecipePreview();
    }
}
