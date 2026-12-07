package de.evolution.client;

import de.evolution.container.CrafterContainer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import de.evolution.blocks.CrafterBlock;


public class CrafterScreen extends ContainerScreen<CrafterContainer> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("evolution", "textures/gui/crafter.png");

    private static final ResourceLocation DISABLED_SLOT_TEXTURE =
            new ResourceLocation("evolution", "textures/gui/disabled_slot.png");

    private static final ResourceLocation POWERED_REDSTONE =
            new ResourceLocation("evolution", "textures/gui/powered_redstone.png");

    private static final ResourceLocation UNPOWERED_REDSTONE =
            new ResourceLocation("evolution", "textures/gui/unpowered_redstone.png");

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

        // Deaktivierte Slots anzeigen
        for (int slot = 0; slot < 9; slot++) {

            if (this.container.isSlotDisabled(slot)) {

                int col = slot % 3;
                int row = slot / 3;

                int x = this.guiLeft + 26 + col * 18;
                int y = this.guiTop + 17 + row * 18;

                Minecraft.getInstance().getTextureManager()
                        .bindTexture(DISABLED_SLOT_TEXTURE);

                AbstractGui.func_238464_a_(
                        matrixStack,
                        x,
                        y,
                        0,
                        0.0F,
                        0.0F,
                        16,
                        16,
                        16,
                        16
                );
            }
        }

        // Redstone-Pfeil anzeigen
        boolean powered = this.container.getTileEntity()
                .getWorld()
                .getBlockState(this.container.getTileEntity().getPos())
                .get(CrafterBlock.TRIGGERED);

        Minecraft.getInstance().getTextureManager().bindTexture(
                powered ? POWERED_REDSTONE : UNPOWERED_REDSTONE
        );

        AbstractGui.func_238464_a_(
                matrixStack,
                this.guiLeft + 96,
                this.guiTop + 35,
                0,
                0.0F,
                0.0F,
                16,
                16,
                16,
                16
        );
    }
}
