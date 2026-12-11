package de.evolution.mixin;

import de.evolution.entity.AxolotlEntity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(EntityPredicate.class)
public abstract class EntityPredicateMixin {

    @Shadow
    private boolean skipAttackChecks;

    @Inject(
            method = "canTarget",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventPlayingDeadTarget(
            @Nullable LivingEntity attacker,
            LivingEntity target,
            CallbackInfoReturnable<Boolean> cir) {

        if (!skipAttackChecks
                && attacker != null
                && target instanceof AxolotlEntity
                && ((AxolotlEntity) target).isPlayingDead()) {

            cir.setReturnValue(false);
        }
    }
}
