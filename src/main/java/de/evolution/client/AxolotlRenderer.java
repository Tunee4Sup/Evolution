package de.evolution.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import de.evolution.Evolution;
import de.evolution.entity.AxolotlEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class AxolotlRenderer extends MobRenderer<AxolotlEntity, AxolotlModel> {
    private static final ResourceLocation[] TEXTURES = {
            texture("lucy"), texture("wild"), texture("gold"), texture("cyan"), texture("blue")
    };

    public AxolotlRenderer(EntityRendererManager manager) {
        super(manager, new AxolotlModel(), 0.35F);
    }

    private static ResourceLocation texture(String variant) {
        return new ResourceLocation(Evolution.MOD_ID, "textures/entity/axolotl/axolotl_" + variant + ".png");
    }

    @Override
    public ResourceLocation getEntityTexture(AxolotlEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected void preRenderCallback(AxolotlEntity entity, MatrixStack matrices, float partialTick) {
        if (entity.isChild()) {
            matrices.scale(0.5F, 0.5F, 0.5F);
        }
    }
}
