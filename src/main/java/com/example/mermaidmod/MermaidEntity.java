package com.example.mermaidmod;

import java.util.Random;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

public class MermaidEntity extends TamableAnimal {
    private static final EntityDataAccessor<Integer> DATA_TAIL_VARIANT_ID =
            SynchedEntityData.defineId(MermaidEntity.class, EntityDataSerializers.INT);
    private static final int VARIANT_COUNT = 5;
    private static final int DROWN_TICK_DELAY = 20;

    private int airTicksOnLand = 0;

    public MermaidEntity(EntityType<? extends MermaidEntity> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(false);
        this.moveControl = new net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl(this, 85, 10, 0.5F, 0.1F, true);
        this.lookControl = new net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createMermaidAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.9)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TAIL_VARIANT_ID, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 1.2, 40));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.1,
                stack -> stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH), false));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2, 6.0F, 2.0F));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !this.isInWater() && !this.isBaby()) {
            airTicksOnLand++;
            if (airTicksOnLand >= DROWN_TICK_DELAY) {
                airTicksOnLand = 0;
                this.hurt(this.damageSources().drown(), 2.0F);
            }
        } else {
            airTicksOnLand = 0;
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isTame() && (stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH))) {
            if (!this.level().isClientSide()) {
                if (this.random.nextInt(3) == 0) {
                    this.tame(player);
                    this.setOrderedToSit(false);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        if (this.isTame() && this.isOwnedBy(player) && stack.is(Items.COD) && this.getHealth() < this.getMaxHealth()) {
            this.heal(4.0F);
            if (!this.level().isClientSide() && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public MermaidEntity getBreedOffspring(ServerLevel level, AgeableMob other) {
        MermaidEntity baby = ModEntities.MERMAID.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            baby.setTailVariant(this.getRandom().nextInt(VARIANT_COUNT));
            baby.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        }
        return baby;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return false;
    }

    public int getTailVariant() {
        return this.entityData.get(DATA_TAIL_VARIANT_ID);
    }

    public void setTailVariant(int variant) {
        this.entityData.set(DATA_TAIL_VARIANT_ID, Math.floorMod(variant, VARIANT_COUNT));
    }

    @Override
    public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            EntitySpawnReason reason, SpawnGroupData spawnGroupData) {
        super.finalizeSpawn(level, difficulty, reason, spawnGroupData);
        this.setTailVariant(this.getRandom().nextInt(VARIANT_COUNT));
        return spawnGroupData;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("TailVariant", this.getTailVariant());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setTailVariant(input.getIntOr("TailVariant", 0));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
    }

    @Override
    public float getWalkTargetValue(net.minecraft.core.BlockPos pos) {
        return this.level().getFluidState(pos).is(Fluids.WATER) ? 10.0F : super.getWalkTargetValue(pos);
    }
}
