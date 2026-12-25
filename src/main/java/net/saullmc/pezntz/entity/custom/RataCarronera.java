package net.saullmc.pezntz.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.saullmc.pezntz.entity.ai.PerseguirDirectoGoal;
import net.saullmc.pezntz.sound.ModSounds;

public class RataCarronera extends Zombie {

    public static final int TICKS_PREPARAR_MORDIDA = 3;

    public static final int DURACION_ANIMACION_ATAQUE = 15;

    public static final double MARGEN_ESQUIVE = 0.75D;

    public static final float VOLUMEN_PASOS = 0.3F;

    public static final int TICKS_ENTRE_CHILLIDOS = 100;

    public final AnimationState attackAnimationState = new AnimationState();

    public int attackAnimationTimeout = 0;

    private int ticksMordida = 0;
    private LivingEntity objetivoMordida;
    private double distanciaMordida;

    public RataCarronera(EntityType<? extends Zombie> pEntityType, Level pLevel) {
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
                .add(Attributes.MAX_HEALTH, 60.0D) // 30 corazones
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D) // 4 corazones de daño
                .add(Attributes.ATTACK_KNOCKBACK, 1.75D);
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
        } else if (this.ticksMordida > 0 && --this.ticksMordida == 0) {
            morder();
        }
    }

    @Override
    public boolean doHurtTarget(Entity pEntity) {
        if (TICKS_PREPARAR_MORDIDA <= 0 || !(pEntity instanceof LivingEntity objetivo)) {
            this.level().broadcastEntityEvent(this, (byte) 4);
            this.playSound(ModSounds.RATA_ATAQUE.get(), 1.0F, this.getVoicePitch());
            return super.doHurtTarget(pEntity);
        }
        if (this.ticksMordida > 0) return false;

        this.objetivoMordida = objetivo;
        this.distanciaMordida = this.distanceTo(objetivo);
        this.ticksMordida = TICKS_PREPARAR_MORDIDA;
        this.level().broadcastEntityEvent(this, (byte) 4);
        this.playSound(ModSounds.RATA_ATAQUE.get(), 1.0F, this.getVoicePitch());
        return true;
    }

    private void morder() {
        LivingEntity objetivo = this.objetivoMordida;
        this.objetivoMordida = null;
        if (objetivo == null || !objetivo.isAlive() || !this.isAlive()) return;
        if (this.distanceTo(objetivo) > this.distanciaMordida + MARGEN_ESQUIVE && !this.isWithinMeleeAttackRange(objetivo)) return;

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
    protected SoundEvent getAmbientSound() {
        return ModSounds.RATA_AMBIENTE.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return TICKS_ENTRE_CHILLIDOS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fuente) {
        return ModSounds.RATA_DOLOR.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RATA_MUERTE.get();
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.RATA_PASOS.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState bloque) {
        this.playSound(this.getStepSound(), VOLUMEN_PASOS, 0.9F + this.random.nextFloat() * 0.25F);
    }
}