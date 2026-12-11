package de.evolution.mixin;

import de.evolution.entity.AxolotlEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrownedEntity.class)
public abstract class DrownedEntityMixin extends ZombieEntity {

    protected DrownedEntityMixin(
            EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
    }

    @Inject(method = "applyEntityAI", at = @At("TAIL"))
    private void addAxolotlTarget(CallbackInfo ci) {

        this.targetSelector.addGoal(4,
                new NearestAttackableTargetGoal<>(
                        this,
                        AxolotlEntity.class,
                        10,
                        true,
                        false,
                        axolotl -> axolotl.isInWater()
                                && !((AxolotlEntity) axolotl).isPlayingDead()
                )
        );
    }
}