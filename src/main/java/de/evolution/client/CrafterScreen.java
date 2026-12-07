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

        int guiLeft = this.guiLeft;
        int guiTop = this.guiTop;

        for (int slot = 0; slot < 9; slot++) {

            if (this.container.isSlotDisabled(slot)) {

                int col = slot % 3;
                int row = slot / 3;

                int x = guiLeft + 62 + col * 18;
                int y = guiTop + 17 + row * 18;

                this.func_238468_a_(
                        matrixStack,
                        x,
                        y,
                        x + 16,
                        y + 16,
                        0x80606060,
                        0x80606060
                );
            }
        }
    }
}
