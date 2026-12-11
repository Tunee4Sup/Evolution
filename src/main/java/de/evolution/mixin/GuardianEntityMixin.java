package de.evolution.mixin;

import de.evolution.entity.AxolotlEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.GuardianEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuardianEntity.class)
public abstract class GuardianEntityMixin extends MonsterEntity {

    protected GuardianEntityMixin(
            EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void addAxolotlTarget(CallbackInfo ci) {

        this.targetSelector.addGoal(1,
                new NearestAttackableTargetGoal<>(
                        this,
                        AxolotlEntity.class,
                        10,
                        true,
                        false,
                        axolotl -> !((AxolotlEntity) axolotl).isPlayingDead()
                                && this.getDistanceSq(axolotl) > 9.0D
                )
        );
    }
}