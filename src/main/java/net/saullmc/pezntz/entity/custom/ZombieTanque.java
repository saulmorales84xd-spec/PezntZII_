package net.saullmc.pezntz.entity.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.saullmc.pezntz.entity.ai.PerseguirDirectoGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class ZombieTanque extends Zombie {

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(ZombieTanque.class, EntityDataSerializers.INT);

    public static final int TICKS_PREPARAR_GOLPE = 9;

    public static final int DURACION_ANIMACION_ATAQUE = 20;

    public static final double MARGEN_ESQUIVE = 0.75D;

    public final AnimationState attackAnimationState = new AnimationState();

    public int attackAnimationTimeout = 0;

    private int ticksGolpe = 0;
    private LivingEntity objetivoGolpe;
    private double distanciaGolpe;

    public ZombieTanque(EntityType<? extends Zombie> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.getAvailableGoals().removeIf(
                envoltorio -> envoltorio.getGoal() instanceof MeleeAttackGoal);

        this.goalSelector.addGoal(2, new PerseguirDirectoGoal(this, 1.0D));
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D) //100 corazones
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D) //7 corazones de daño
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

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
            boolean success = super.doHurtTarget(pEntity);
            if (success) {
                this.level().broadcastEntityEvent(this, (byte) 4);
            }
            return success;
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

        super.doHurtTarget(objetivo);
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
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public void setBaby(boolean childZombie) {
    }

    public int getVariant() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, variant);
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