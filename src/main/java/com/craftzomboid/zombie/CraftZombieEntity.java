package com.craftzomboid.zombie;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import com.craftzomboid.zombie.goals.InvestigateSoundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

/**
 * Standalone zombie entity — does NOT subclass vanilla Zombie so it skips
 * vanilla baby logic, villager-conversion, drowned-conversion, sunburn, and
 * the daylight-burn timer (modpack-friendly + simpler reasoning).
 *
 * Variants are encoded as a single byte in SynchedEntityData. Sound perception
 * goal will be wired in once SoundPerceptionManager exists; for first pass the
 * entity uses MeleeAttackGoal + NearestAttackableTargetGoal on Player.
 */
public class CraftZombieEntity extends Monster {

    private static final EntityDataAccessor<Byte> DATA_VARIANT =
            SynchedEntityData.defineId(CraftZombieEntity.class, EntityDataSerializers.BYTE);

    private static final Random VARIANT_RNG = new Random();

    public CraftZombieEntity(EntityType<? extends CraftZombieEntity> type, Level level) {
        super(type, level);
    }

    /** Vanilla Mob attribute supplier. Register via EntityAttributeCreationEvent. */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 35.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.05)
                .add(Attributes.ARMOR, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new InvestigateSoundGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public ZombieVariant getVariant() {
        return ZombieVariant.byOrdinal(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(ZombieVariant variant) {
        this.entityData.set(DATA_VARIANT, (byte) variant.ordinal());
        applyVariantAttributes(variant);
    }

    private void applyVariantAttributes(ZombieVariant variant) {
        var speedAttr  = this.getAttribute(Attributes.MOVEMENT_SPEED);
        var healthAttr = this.getAttribute(Attributes.MAX_HEALTH);
        var damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (speedAttr == null || healthAttr == null || damageAttr == null) return;
        switch (variant) {
            case SHAMBLER -> {
                speedAttr.setBaseValue(0.18);
                healthAttr.setBaseValue(18.0);
                damageAttr.setBaseValue(3.0);
                this.setHealth(this.getMaxHealth());
            }
            case CRAWLER -> {
                speedAttr.setBaseValue(0.10);
                healthAttr.setBaseValue(14.0);
                damageAttr.setBaseValue(2.5);
                this.setHealth(this.getMaxHealth());
            }
            case STALKER -> {
                speedAttr.setBaseValue(0.24);
                healthAttr.setBaseValue(22.0);
                damageAttr.setBaseValue(3.5);
                this.setHealth(this.getMaxHealth());
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Variant", this.entityData.get(DATA_VARIANT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_VARIANT, tag.getByte("Variant"));
        applyVariantAttributes(getVariant());
    }

    @SuppressWarnings("deprecation")
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, net.minecraft.world.DifficultyInstance diff,
                                        MobSpawnType reason, @Nullable SpawnGroupData group,
                                        @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(world, diff, reason, group, tag);
        ZombieVariant pick = pickVariantForSpawn();
        setVariant(pick);
        return data;
    }

    private static ZombieVariant pickVariantForSpawn() {
        float r = VARIANT_RNG.nextFloat();
        if (r < 0.75f) return ZombieVariant.SHAMBLER;
        if (r < 0.92f) return ZombieVariant.CRAWLER;
        return ZombieVariant.STALKER;
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ZOMBIE_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ZOMBIE_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ZOMBIE_DEATH; }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        // Bite/scratch payload routed via custom DamageTypes lands in
        // Phase 3.3 InfectionHandler. Phase 1.2 LivingDamageHandler already
        // creates a wound from vanilla damage.
        return super.doHurtTarget(target);
    }
}
