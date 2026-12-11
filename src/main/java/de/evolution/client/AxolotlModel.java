package de.evolution.client;

import com.google.common.collect.ImmutableList;
import de.evolution.entity.AxolotlEntity;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class AxolotlModel extends SegmentedModel<AxolotlEntity> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer[] legs = new ModelRenderer[4];

    public AxolotlModel() {
        textureWidth = 64;
        textureHeight = 64;
        body = new ModelRenderer(this, 0, 11);
        body.setRotationPoint(0, 19.5F, 5);
        body.addBox(-4, -2, -9, 8, 4, 10);
        body.setTextureOffset(2, 17).addBox(0, -3, -8, 0, 5, 9);
        head = part(body, 0, 1, 0, 0, -9);
        head.addBox(-4, -3, -5, 8, 5, 5);
        part(head, 3, 37, 0, -3, -1).addBox(-4, -3, 0, 8, 3, 0);
        part(head, 0, 40, -4, 0, -1).addBox(-3, -5, 0, 3, 7, 0);
        part(head, 11, 40, 4, 0, -1).addBox(0, -5, 0, 3, 7, 0);
        tail = part(body, 2, 19, 0, 0, 1);
        tail.addBox(0, -3, 0, 0, 5, 12);
        for (int i = 0; i < legs.length; i++) {
            boolean left = i % 2 == 0;
            legs[i] = part(body, 2, 13, left ? 3.5F : -3.5F, 1, i < 2 ? -8 : -1);
            legs[i].addBox(left ? -1 : -2, 0, 0, 3, 5, 0);
        }
    }

    private ModelRenderer part(ModelRenderer parent, int u, int v, float x, float y, float z) {
        ModelRenderer child = new ModelRenderer(this, u, v);
        child.setRotationPoint(x, y, z);
        parent.addChild(child);
        return child;
    }

    @Override
    public Iterable<ModelRenderer> getParts() {
        return ImmutableList.of(body);
    }

    @Override
    public void setRotationAngles(AxolotlEntity entity, float stride,
                                  float movement, float ticks,
                                  float yaw, float pitch) {

        // Zusätzliche Rotationen zurücksetzen
        body.rotateAngleX = 0;
        body.rotateAngleZ = 0;
        head.rotateAngleZ = 0;
        tail.rotateAngleX = 0;
        tail.rotateAngleZ = 0;

        // Totstellanimation
        if (entity.isPlayingDead()) {

            body.rotateAngleX = -0.15F;
            body.rotateAngleY = 0;
            body.rotateAngleZ = 1.35F;

            head.rotateAngleX = 0.1F;
            head.rotateAngleY = 0;
            head.rotateAngleZ = 0;

            tail.rotateAngleY = 0.1F;

            for (int i = 0; i < legs.length; i++) {
                float side = i % 2 == 0 ? 1 : -1;

                legs[i].rotateAngleX = 0.6F;
                legs[i].rotateAngleY = 0;
                legs[i].rotateAngleZ = -side * 0.3F;
            }

            return;
        }

        // Bestehende normale Animationen
        float wave = MathHelper.sin(ticks * 0.18F);
        boolean swimming = entity.isInWater();

        head.rotateAngleY = yaw * 0.008F;
        head.rotateAngleX = pitch * 0.008F;

        body.rotateAngleY = swimming ? wave * 0.08F : 0;

        tail.rotateAngleY = wave * (swimming ? 0.45F : 0.12F);

        for (int i = 0; i < legs.length; i++) {
            float side = i % 2 == 0 ? 1 : -1;

            legs[i].rotateAngleY = 0;
            legs[i].rotateAngleZ = -side * 0.8F;

            legs[i].rotateAngleX = swimming
                    ? 0.8F + wave * 0.12F
                    : MathHelper.cos(stride * 0.7F)
                    * movement * (i < 2 ? side : -side);
        }
    }
}
