package net.saullmc.pezntz.entity.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.saullmc.pezntz.effect.ModEffects;
import org.jetbrains.annotations.Nullable;
import net.saullmc.pezntz.entity.ai.PerseguirDirectoGoal;

public class ZombieParasitador extends Zombie {
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(ZombieParasitador.class, EntityDataSerializers.INT);

    public static final int TICKS_PREPARAR_GOLPE = 4;

    public static final int DURACION_ANIMACION_ATAQUE = 18;

    public static final double MARGEN_ESQUIVE = 0.75D;

    public final AnimationState attackAnimationState = new AnimationState();

    public int attackAnimationTimeout = 0;

    private int ticksGolpe = 0;
    private LivingEntity objetivoGolpe;
    private double distanciaGolpe;

    public ZombieParasitador(EntityType<? extends Zombie> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PerseguirDirectoGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D) //20 corazones
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D) // 3.5 corazones de daño
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, variant);
    }

    @Override
    public boolean isBaby() { return false; }

    @Override
    public void setBaby(boolean childZombie) { }

    @Override
    protected boolean isSunSensitive() { return false; }

    @Override
    protected boolean convertsInWater() { return false; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.attackAnimationTimeout > 0) {
                this.attackAnimationTimeout--;
            } else {
                this.attackAnimationState.stop();
            }
        } else if (this.ticksGolpe > 0 && --this.ticksGolpe == 0) {
            golpear();
        }
    }

    @Override
    public boolean doHurtTarget(Entity pEntity) {
        if (TICKS_PREPARAR_GOLPE <= 0 || !(pEntity instanceof LivingEntity objetivo)) {
            this.level().broadcastEntityEvent(this, (byte) 4);
            return golpeConPlaga(pEntity);
        }
        if (this.ticksGolpe > 0) return false;

        this.objetivoGolpe = objetivo;
        this.distanciaGolpe = this.distanceTo(objetivo);
        this.ticksGolpe = TICKS_PREPARAR_GOLPE;
        this.level().broadcastEntityEvent(this, (byte) 4);
        return true;
    }

    private void golpear() {
        LivingEntity objetivo = this.objetivoGolpe;
        this.objetivoGolpe = null;
        if (objetivo == null || !objetivo.isAlive() || !this.isAlive()) return;
        if (this.distanceTo(objetivo) > this.distanciaGolpe + MARGEN_ESQUIVE && !this.isWithinMeleeAttackRange(objetivo)) return;

        golpeConPlaga(objetivo);
    }

    private boolean golpeConPlaga(Entity pEntity) {
        boolean hurt = super.doHurtTarget(pEntity);
        if (hurt && pEntity instanceof Player player) {
            player.addEffect(new MobEffectInstance(ModEffects.PLAGA.get(), 1200, 0, false, false, true));
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte pId) {
        if (pId == 4) {
            this.attackAnimationState.start(this.tickCount);
            this.attackAnimationTimeout = DURACION_ANIMACION_ATAQUE;
        } else {
            super.handleEntityEvent(pId);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("Variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setVariant(pCompound.getInt("Variant"));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        this.setVariant(this.random.nextInt(5));
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }
}