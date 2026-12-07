package de.evolution.client;

import de.evolution.container.CrafterContainer;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

public class CrafterScreen extends ContainerScreen<CrafterContainer> {

    public CrafterScreen(
            CrafterContainer container,
            PlayerInventory inventory,
            ITextComponent title) {

        super(container, inventory, title);
    }

    @Override
    protected void func_230450_a_(
            MatrixStack matrixStack,
            float partialTicks,
            int mouseX,
            int mouseY) {

        // Hintergrund ergänzen wir später.
    }
}