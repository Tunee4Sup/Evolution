package de.evolution.mixin;

import de.evolution.entity.AxolotlEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {

    @Inject(
            method = "setAttackTarget",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventPlayingDeadAttackTarget(
            LivingEntity target,
            CallbackInfo ci) {

        if (target instanceof AxolotlEntity
                && ((AxolotlEntity) target).isPlayingDead()) {

            ci.cancel();
        }
    }
}