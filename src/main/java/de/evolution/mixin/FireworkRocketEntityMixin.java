
package de.evolution.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.vector.Vector3d;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;setMotion(Lnet/minecraft/util/math/vector/Vector3d;)V"
            )
    )
    private void evolution$disableElytraBoost(
            LivingEntity entity,
            Vector3d motion
    ) {
        // Absichtlich leer:
        // Verhindert nur die Elytra-Beschleunigung.
    }
}