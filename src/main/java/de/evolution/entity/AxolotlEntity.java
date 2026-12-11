package de.evolution.entity;

import de.evolution.registry.ModEntities;
import de.evolution.registry.ModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.fish.AbstractFishEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.*;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.ai.goal.Goal;
import java.util.EnumSet;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.GuardianEntity;

public class AxolotlEntity extends AnimalEntity {
    private static final DataParameter<Integer> VARIANT =
            EntityDataManager.createKey(AxolotlEntity.class, DataSerializers.VARINT);
    private static final int BLUE = 4;
    private static final int DRY_TICKS = 6000;
    private static final DataParameter<Boolean> PLAYING_DEAD =
            EntityDataManager.createKey(
                    AxolotlEntity.class, DataSerializers.BOOLEAN
            );

    private static final int PLAY_DEAD_DURATION = 200;

    private int playDeadTicks = 0;

    public AxolotlEntity(EntityType<? extends AxolotlEntity> type, World world) {
        super(type, world);
        setPathPriority(PathNodeType.WATER, 0);
        moveController = new SwimController(this);
    }

    public static AttributeModifierMap.MutableAttribute attributes() {
        return MobEntity.func_233666_p_()
                .func_233815_a_(Attributes.field_233818_a_, 14)
                .func_233815_a_(Attributes.field_233821_d_, 0.18)
                .func_233815_a_(Attributes.field_233823_f_, 2);
    }

    public static boolean isHabitat(ServerWorld world, BlockPos pos) {
        return world.func_234923_W_() == World.field_234918_g_ && pos.getY() < world.getSeaLevel()
                && world.getFluidState(pos).isTagged(FluidTags.WATER) && world.getLight(pos) == 0;
    }

    private void clearEnemyTargets() {
        for (MobEntity mob : world.getEntitiesWithinAABB(
                MobEntity.class,
                this.getBoundingBox().grow(16.0D),
                mob -> mob.getAttackTarget() == this)) {

            mob.setAttackTarget(null);
        }
    }

    @Override
    public boolean isNotColliding(IWorldReader world) {
        return world.checkNoEntityCollision(this);
    }

    @Override
    public boolean canDespawn(double distanceToPlayer) {
        return !isNoDespawnRequired() && !hasCustomName();
    }

    @Override
    public float getBlockPathWeight(BlockPos pos, IWorldReader world) {
        return world.getFluidState(pos).isTagged(FluidTags.WATER) ? 10 : super.getBlockPathWeight(pos, world);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new PlayDeadGoal());
        goalSelector.addGoal(1, new FindWaterGoal(this));
        goalSelector.addGoal(2, new BreedGoal(this, 1));
        goalSelector.addGoal(3, new TemptGoal(this, 1,
                Ingredient.fromItems(Items.TROPICAL_FISH_BUCKET), false));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1, 40));

        // Ertrunkene
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this, DrownedEntity.class, 10, true, false,
                prey -> isInWater()
                        && prey.isInWater()
                        && !isPlayingDead()
        ));

        // Wächter und große Wächter
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this, GuardianEntity.class, 10, true, false,
                prey -> isInWater()
                        && prey.isInWater()
                        && !isPlayingDead()
        ));

        // Passive Beutetiere
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, AbstractFishEntity.class, 50, true, false,
                prey -> isInWater()
                        && prey.isInWater()
                        && !isChild()
                        && !isInLove()
                        && !isPlayingDead()
        ));
    }

    private class PlayDeadGoal extends Goal {

        public PlayDeadGoal() {
            this.setMutexFlags(EnumSet.of(
                    Goal.Flag.MOVE,
                    Goal.Flag.LOOK,
                    Goal.Flag.JUMP
            ));
        }

        @Override
        public boolean shouldExecute() {
            return isPlayingDead();
        }

        @Override
        public boolean shouldContinueExecuting() {
            return isPlayingDead();
        }

        @Override
        public void startExecuting() {
            getNavigator().clearPath();
            setAttackTarget(null);
        }

        @Override
        public void tick() {
            getNavigator().clearPath();
            setAttackTarget(null);
        }
    }

    @Override
    protected PathNavigator createNavigator(World world) {
        return new GroundPathNavigator(this, world) {
            @Override
            protected PathFinder getPathFinder(int range) {
                nodeProcessor = new WalkAndSwimNodeProcessor();
                return new PathFinder(nodeProcessor, range);
            }

            @Override
            protected boolean canNavigate() {
                return isInWater() || super.canNavigate();
            }

            @Override
            protected Vector3d getEntityPosition() {
                return isInWater() ? getPositionVec() : super.getEntityPosition();
            }
        };
    }

    private static class SwimController extends MovementController {

        private final AxolotlEntity axolotl;

        SwimController(AxolotlEntity axolotl) {
            super(axolotl);
            this.axolotl = axolotl;
        }

        @Override
        public void tick() {

            // Keine eigenständige Bewegung beim Totstellen
            if (axolotl.isPlayingDead()) {
                action = Action.WAIT;
                mob.setAIMoveSpeed(0);
                return;
            }

            if (!mob.isInWater()) {
                super.tick();
                return;
            }

            mob.setAIMoveSpeed(0);

            if (action == Action.MOVE_TO && !mob.getNavigator().noPath()) {
                Vector3d direction = new Vector3d(posX, posY, posZ)
                        .subtract(mob.getPositionVec()).normalize();

                float yaw = (float) Math.toDegrees(
                        Math.atan2(direction.z, direction.x)) - 90;

                mob.rotationYaw = limitAngle(mob.rotationYaw, yaw, 30);
                mob.renderYawOffset = mob.rotationYaw;
                mob.setMotion(mob.getMotion().add(direction.scale(speed * 0.02)));
            }
        }
    }

    @Override
    public void travel(Vector3d input) {
        if (isServerWorld() && isInWater()) {
            move(MoverType.SELF, getMotion());
            setMotion(getMotion().scale(0.85));
        } else {
            super.travel(input);
        }
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public int getMaxAir() {
        return DRY_TICKS;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        float healthBefore = this.getHealth();

        boolean damaged = super.attackEntityFrom(source, amount);

        if (damaged
                && !world.isRemote
                && this.isAlive()
                && this.isInWater()
                && !this.isPlayingDead()
                && source.getTrueSource() != null
                && source != DamageSource.DRYOUT
                && this.rand.nextInt(3) == 0
                && (this.rand.nextInt(3) < amount
                || healthBefore / this.getMaxHealth() < 0.5F)) {

            this.playDeadTicks = PLAY_DEAD_DURATION;
            this.setPlayingDead(true);
            this.addPotionEffect(
                    new EffectInstance(Effects.REGENERATION, PLAY_DEAD_DURATION, 0)
            );
            this.clearEnemyTargets();
        }

        return damaged;
    }

    @Override
    public void baseTick() {
        int previousAir = getAir();
        super.baseTick();

        if (isAlive() && !world.isRemote) {

            // Bestehende Austrocknungslogik
            int air = isWet() ? DRY_TICKS : previousAir - 1;

            if (air <= -20) {
                attackEntityFrom(DamageSource.DRYOUT, 2);
                air = 0;
            }

            setAir(air);

            // Totstell-Timer
            if (playDeadTicks > 0) {
                playDeadTicks--;

                if (playDeadTicks == 0 || !isInWater()) {
                    playDeadTicks = 0;
                    setPlayingDead(false);
                }
            }
        }
    }

    @Override
    protected void registerData() {
        super.registerData();
        dataManager.register(VARIANT, 0);
        dataManager.register(PLAYING_DEAD, false);
    }

    public int getVariant() {
        return dataManager.get(VARIANT);
    }

    public boolean isPlayingDead() {
        return dataManager.get(PLAYING_DEAD);
    }

    private void setPlayingDead(boolean playingDead) {
        dataManager.set(PLAYING_DEAD, playingDead);
    }

    @Override
    public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason,
            ILivingEntityData group, CompoundNBT tag) {
        dataManager.set(VARIANT, rand.nextInt(BLUE));
        if (reason == SpawnReason.BUCKET) {
            enablePersistence();
        }
        return super.onInitialSpawn(world, difficulty, reason, group, tag);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.getItem() == Items.TROPICAL_FISH_BUCKET;
    }

    @Override
    protected void consumeItemFromStack(PlayerEntity player, ItemStack food) {
        if (!player.abilities.isCreativeMode) {
            Hand hand = player.getHeldItemMainhand() == food ? Hand.MAIN_HAND : Hand.OFF_HAND;
            player.setHeldItem(hand, DrinkHelper.func_242398_a(food, player, new ItemStack(Items.WATER_BUCKET)));
        }
    }

    @Override
    public AxolotlEntity func_241840_a(ServerWorld world, AgeableEntity mate) {
        AxolotlEntity baby = ModEntities.AXOLOTL.create(world);
        int inherited = rand.nextBoolean() ? getVariant() : ((AxolotlEntity) mate).getVariant();
        baby.dataManager.set(VARIANT, rand.nextInt(1200) == 0 ? BLUE : inherited);
        baby.enablePersistence();
        return baby;
    }

    @Override
    public ActionResultType func_230254_b_(PlayerEntity player, Hand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!isAlive() || held.getItem() != Items.WATER_BUCKET) {
            return super.func_230254_b_(player, hand);
        }
        if (!world.isRemote) {
            ItemStack bucket = new ItemStack(ModItems.AXOLOTL_BUCKET.get());
            CompoundNBT data = bucket.getOrCreateChildTag("EntityTag");
            data.putInt("Variant", getVariant());
            data.putInt("Age", getGrowingAge());
            data.putFloat("Health", getHealth());
            if (hasCustomName()) {
                bucket.setDisplayName(getCustomName());
            }
            CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayerEntity) player, bucket);
            player.setHeldItem(hand, DrinkHelper.func_241445_a_(held, player, bucket, false));
            playSound(SoundEvents.ITEM_BUCKET_FILL_FISH, 1, 1);
            remove();
        }
        return ActionResultType.func_233537_a_(world.isRemote);
    }

    @Override
    public void writeAdditional(CompoundNBT tag) {
        super.writeAdditional(tag);
        tag.putInt("Variant", getVariant());
    }

    @Override
    public void readAdditional(CompoundNBT tag) {
        super.readAdditional(tag);
        dataManager.set(VARIANT, MathHelper.clamp(tag.getInt("Variant"), 0, BLUE));
    }

    @Override
    public IPacket<?> createSpawnPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
