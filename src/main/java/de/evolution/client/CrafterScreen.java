package de.evolution.client;

import de.evolution.container.CrafterContainer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;


public class CrafterScreen extends ContainerScreen<CrafterContainer> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("evolution", "textures/gui/crafter.png");

    public CrafterScreen(
            CrafterContainer container,
            PlayerInventory inventory,
            ITextComponent title) {

        super(container, inventory, title);
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void func_230450_a_(
            MatrixStack matrixStack,
            float partialTicks,
            int mouseX,
            int mouseY) {

        Minecraft.getInstance().getTextureManager().bindTexture(TEXTURE);

        AbstractGui.func_238464_a_(
                matrixStack,
                this.guiLeft,
                this.guiTop,
                0,
                0.0F,
                0.0F,
                this.xSize,
                this.ySize,
                256,
                256
        );

        // Deaktivierte Slots grau markieren
        for (int slot = 0; slot < 9; slot++) {

            if (this.container.isSlotDisabled(slot)) {

                int col = slot % 3;
                int row = slot / 3;

                int x = this.guiLeft + 26 + col * 18;
                int y = this.guiTop + 17 + row * 18;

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
