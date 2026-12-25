package net.saullmc.pezntz.entity.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.saullmc.pezntz.item.ModItems;
import net.saullmc.pezntz.item.custom.BidonGasolina;
import net.saullmc.pezntz.item.custom.KitVehiculos;
import net.saullmc.pezntz.item.custom.LlaveVehiculo;
import net.saullmc.pezntz.sound.ModSounds;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class VehiculoBase extends PathfinderMob {

    public static final int MAX_ASIENTOS = 8;

    private static final List<EntityDataAccessor<Integer>> ASIENTOS = new ArrayList<>();

    static {
        for (int i = 0; i < MAX_ASIENTOS; i++) {
            ASIENTOS.add(SynchedEntityData.defineId(VehiculoBase.class, EntityDataSerializers.INT));
        }
    }

    private static final EntityDataAccessor<Float> COMBUSTIBLE =
            SynchedEntityData.defineId(VehiculoBase.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> ENCENDIDO =
            SynchedEntityData.defineId(VehiculoBase.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Float> GIRO_RUEDA =
            SynchedEntityData.defineId(VehiculoBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> ARDIENDO =
            SynchedEntityData.defineId(VehiculoBase.class, EntityDataSerializers.BOOLEAN);

    protected static final double VELOCIDAD_CAIDA_MAXIMA = -3.92D;

    protected static final int TICKS_CHOQUE_PARA_FRENAR = 2;

    protected static final float FRENADO_POR_CHOQUE = 0.6F;

    protected static final double AVANCE_MINIMO_CHOQUE = 0.35D;

    protected float velocidadActual;

    private double ultimaX;
    private double ultimaZ;

    private boolean subioUltimoMovimiento;

    private int ticksChocando;

    protected VehiculoBase(EntityType<? extends PathfinderMob> tipo, Level nivel) {
        super(tipo, nivel);
        this.setMaxUpStep(1.1F);
    }

    public abstract float[][] getAsientos();

    public abstract float getCombustibleMaximo();

    public abstract Item getLlave();

    public boolean combustibleInfinito() {
        return false;
    }

    public boolean esAcuatico() {
        return false;
    }

    public boolean usaCombustible() {
        return this.getCombustibleMaximo() > 0.0F;
    }

    public boolean usaLlave() {
        return true;
    }

    public static final boolean NECESITA_LLAVE_PARA_MANEJAR = true;

    public float getVelocidadMaxima() {
        return 0.6F;
    }

    public float getAceleracion() {
        return 0.02F;
    }

    public float getGiro() {
        return 3.0F;
    }

    public float getGastoPorBloque() {
        return 1.5F;
    }

    public static final int GASOLINA_POR_SEGUNDO = 120;

    public static final double ALCANCE_RECARGA = 5.0D;

    public static int gasolinaPorTick() {
        return Math.max(1, Math.round(GASOLINA_POR_SEGUNDO / 20.0F));
    }

    private long ultimoTickRecarga = -1L;

    public static final boolean EXPLOTAR_AL_MORIR = true;

    public static final int EXPLOSIONES_DE_EFECTO = 2;

    public static final int TICKS_ENTRE_EXPLOSIONES = 15;

    public static final float POTENCIA_EXPLOSION_FINAL = 4.0F;

    public static final boolean EXPLOSION_FINAL_ROMPE_BLOQUES = true;

    public static final boolean EXPLOSION_FINAL_PRENDE_FUEGO = true;

    public static final boolean QUEDA_LA_CHATARRA = true;

    public static final int MINUTOS_PARA_DESAPARECER = 5;

    public static final int MINUTOS_MAXIMOS_ARDIENDO = 0;

    public static final boolean LA_LLUVIA_LO_APAGA = false;

    public static final int SEGUNDOS_HUMEANDO = 15;

    public static final boolean ARDE_MIENTRAS_EXPLOTA = true;

    public static final double DISTANCIA_EFECTOS = 96.0D;

    private int ticksExplotando = 0;

    private boolean exploto = false;

    private int ticksArdiendo = 0;

    private int ticksApagado = 0;

    private boolean motorSonando = false;

    public boolean estaArdiendo() {
        return this.entityData.get(ARDIENDO);
    }

    private void setArdiendo(boolean ardiendo) {
        this.entityData.set(ARDIENDO, ardiendo);
    }

    public boolean esChatarra() {
        return this.exploto;
    }

    public boolean explotaAlMorir() {
        return EXPLOTAR_AL_MORIR && this.usaCombustible();
    }

    public float getEscalaHud() {
        return 1.0F;
    }

    public float getOffsetHudX() {
        return 0.0F;
    }

    public float getOffsetHudY() {
        return 0.0F;
    }

    public int getNumeroDeAsientos() {
        return Math.min(this.getAsientos().length, MAX_ASIENTOS);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        for (EntityDataAccessor<Integer> asiento : ASIENTOS) {
            this.entityData.define(asiento, -1);
        }
        this.entityData.define(COMBUSTIBLE, this.getCombustibleMaximo());
        this.entityData.define(ENCENDIDO, false);
        this.entityData.define(GIRO_RUEDA, 0.0F);
        this.entityData.define(ARDIENDO, false);
    }

    public float getCombustible() {
        return this.entityData.get(COMBUSTIBLE);
    }

    public void setCombustible(float cantidad) {
        this.entityData.set(COMBUSTIBLE, Mth.clamp(cantidad, 0.0F, Math.max(1.0F, this.getCombustibleMaximo())));
    }

    public boolean tieneCombustible() {
        return !this.usaCombustible() || this.combustibleInfinito() || this.getCombustible() > 0.0F;
    }

    public boolean estaDesbloqueado() {
        return !NECESITA_LLAVE_PARA_MANEJAR || !this.usaLlave() || this.entityData.get(ENCENDIDO);
    }

    public void setDesbloqueado(boolean desbloqueado) {
        this.entityData.set(ENCENDIDO, desbloqueado);
    }

    public boolean estaEncendido() {
        return this.estaDesbloqueado() && this.isAlive() && this.getControllingPassenger() != null;
    }

    public float getGiroRueda() {
        return this.entityData.get(GIRO_RUEDA);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Combustible", this.getCombustible());
        tag.putBoolean("Encendido", this.entityData.get(ENCENDIDO));
        tag.putInt("TicksExplotando", this.ticksExplotando);
        tag.putBoolean("Exploto", this.exploto);
        tag.putBoolean("Ardiendo", this.estaArdiendo());
        tag.putInt("TicksArdiendo", this.ticksArdiendo);
        tag.putInt("TicksApagado", this.ticksApagado);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setCombustible(tag.contains("Combustible") ? tag.getFloat("Combustible") : this.getCombustibleMaximo());
        this.setDesbloqueado(tag.getBoolean("Encendido"));
        this.ticksExplotando = tag.getInt("TicksExplotando");
        this.exploto = tag.getBoolean("Exploto");
        this.setArdiendo(tag.getBoolean("Ardiendo"));
        this.ticksArdiendo = tag.getInt("TicksArdiendo");
        this.ticksApagado = tag.getInt("TicksApagado");
    }

    public int getAsientoDe(Entity entidad) {
        for (int i = 0; i < this.getNumeroDeAsientos(); i++) {
            if (this.entityData.get(ASIENTOS.get(i)) == entidad.getId()) return i;
        }
        return -1;
    }

    public boolean asientoLibre(int indice) {
        if (indice < 0 || indice >= this.getNumeroDeAsientos()) return false;
        return this.entityData.get(ASIENTOS.get(indice)) == -1;
    }

    private void ocupar(int indice, int idEntidad) {
        if (indice >= 0 && indice < MAX_ASIENTOS) {
            this.entityData.set(ASIENTOS.get(indice), idEntidad);
        }
    }

    public boolean cambiarDeAsiento(Entity entidad) {
        int actual = this.getAsientoDe(entidad);
        if (actual < 0) return false;

        int total = this.getNumeroDeAsientos();
        for (int paso = 1; paso < total; paso++) {
            int destino = (actual + paso) % total;
            if (this.asientoLibre(destino)) {
                this.ocupar(actual, -1);
                this.ocupar(destino, entidad.getId());
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity pasajero) {
        return this.getPassengers().size() < this.getNumeroDeAsientos();
    }

    @Override
    protected void addPassenger(Entity pasajero) {
        super.addPassenger(pasajero);
        if (this.level().isClientSide) return;

        for (int i = 0; i < this.getNumeroDeAsientos(); i++) {
            if (this.asientoLibre(i)) {
                this.ocupar(i, pasajero.getId());
                return;
            }
        }
    }

    @Override
    protected void removePassenger(Entity pasajero) {
        super.removePassenger(pasajero);
        if (this.level().isClientSide) return;

        int asiento = this.getAsientoDe(pasajero);
        if (asiento >= 0) this.ocupar(asiento, -1);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        int idConductor = this.entityData.get(ASIENTOS.get(0));
        if (idConductor == -1) return null;

        Entity conductor = this.level().getEntity(idConductor);
        return (conductor instanceof LivingEntity vivo && this.hasPassenger(conductor)) ? vivo : null;
    }

    @Override
    protected void positionRider(Entity pasajero, Entity.MoveFunction callback) {
        if (!this.hasPassenger(pasajero)) return;

        int asiento = this.getAsientoDe(pasajero);
        if (asiento < 0) asiento = 0;

        float[][] sitios = this.getAsientos();
        if (asiento >= sitios.length) asiento = sitios.length - 1;

        float adelante = sitios[asiento][0];
        float altura = sitios[asiento][1];
        float lado = sitios[asiento].length > 2 ? sitios[asiento][2] : 0.0F;

        float rot = this.yBodyRot * ((float) Math.PI / 180F);

        double offsetX = Math.sin(-rot) * adelante + Math.cos(rot) * lado;
        double offsetZ = Math.cos(rot) * adelante + Math.sin(rot) * lado;

        callback.accept(pasajero, this.getX() + offsetX, this.getY() + altura, this.getZ() + offsetZ);
    }

    @Override
    public void onPassengerTurned(Entity pasajero) {
        if (this.getAsientoDe(pasajero) != 0) return;

        pasajero.setYBodyRot(this.getYRot());
        float f = Mth.wrapDegrees(pasajero.getYRot() - this.getYRot());
        float f1 = Mth.clamp(f, -105.0F, 105.0F);
        pasajero.yRotO += f1 - f;
        pasajero.setYRot(pasajero.getYRot() + f1 - f);
        pasajero.setYHeadRot(pasajero.getYRot());
    }

    protected void usarLlave(Player jugador, ItemStack llave) {
        UUID mio = this.getUUID();

        if (!LlaveVehiculo.estaEmparejada(llave)) {
            LlaveVehiculo.emparejar(llave, mio);
            this.setDesbloqueado(true);

            jugador.displayClientMessage(
                    Component.literal("Llave emparejada con este vehículo").withStyle(ChatFormatting.GOLD), true);
            this.level().playSound(null, this.blockPosition(),
                    SoundEvents.IRON_DOOR_OPEN, SoundSource.NEUTRAL, 0.7F, 1.4F);
            return;
        }

        jugador.displayClientMessage(
                Component.literal("Esta llave no es de este vehículo").withStyle(ChatFormatting.RED), true);
        this.level().playSound(null, this.blockPosition(),
                SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.5F, 0.8F);
    }

    private void sonidosDeMotor() {
        if (!this.usaCombustible()) return;

        boolean funcionando = this.estaEncendido() && this.tieneCombustible();
        if (funcionando == this.motorSonando) return;
        this.motorSonando = funcionando;

        if (!this.isAlive()) return;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                funcionando ? ModSounds.VEHICULO_ARRANQUE.get() : ModSounds.VEHICULO_APAGADO.get(),
                SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    @Override
    public InteractionResult mobInteract(Player jugador, InteractionHand mano) {
        ItemStack enMano = jugador.getItemInHand(mano);

        if (enMano.getItem() instanceof KitVehiculos) {
            if (!this.level().isClientSide()) {
                KitVehiculos.reparar(this, jugador, enMano);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (enMano.getItem() instanceof LlaveVehiculo && this.usaLlave()) {
            if (!enMano.is(this.getLlave())) {
                if (!this.level().isClientSide()) {
                    jugador.displayClientMessage(
                            Component.literal("Esa no es la llave de este vehículo").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide());
            }

            if (!LlaveVehiculo.sirvePara(enMano, this.getUUID())) {
                if (!this.level().isClientSide()) {
                    usarLlave(jugador, enMano);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide());
            }

            if (!this.level().isClientSide()) {
                this.setDesbloqueado(true);
            }
        }

        if (jugador.isShiftKeyDown() && enMano.getItem() instanceof BidonGasolina
                && this.usaCombustible() && !this.combustibleInfinito()) {
            return InteractionResult.CONSUME;
        }

        if (this.asientoLibre(0)) {
            jugador.setYRot(this.getYRot());
            jugador.setXRot(0.0F);
            jugador.setYBodyRot(this.getYRot());
            jugador.setYHeadRot(this.getYRot());
        }

        if (!this.level().isClientSide) {
            jugador.startRiding(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public boolean recargarConBidon(ServerPlayer jugador) {
        if (!this.isAlive() || !this.usaCombustible() || this.combustibleInfinito()) return false;

        ItemStack bidon = jugador.getMainHandItem();
        if (!(bidon.getItem() instanceof BidonGasolina)) return false;

        long ahora = this.level().getGameTime();
        if (ahora == this.ultimoTickRecarga) return false;

        int enBidon = BidonGasolina.getGasolina(bidon);
        float falta = this.getCombustibleMaximo() - this.getCombustible();
        if (enBidon <= 0 || falta <= 0.0F) return false;

        this.ultimoTickRecarga = ahora;

        int pasa = Math.min(gasolinaPorTick(), Math.min(enBidon, (int) Math.ceil(falta)));
        this.setCombustible(this.getCombustible() + pasa);

        if (!jugador.getAbilities().instabuild) {
            BidonGasolina.setGasolina(bidon, enBidon - pasa);
        }

        if (ahora % 10 == 0) {
            this.level().playSound(null, this.blockPosition(),
                    SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 0.4F, 1.4F);
        }

        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;

        if (this.usaCombustible() && !this.combustibleInfinito()
                && this.isVehicle() && this.getCombustible() > 0.0F) {

            double dx = this.getX() - this.ultimaX;
            double dz = this.getZ() - this.ultimaZ;
            double avance = Math.sqrt(dx * dx + dz * dz);

            if (avance > 0.02D) {
                this.setCombustible(this.getCombustible() - (float) (avance * this.getGastoPorBloque()));
            }
        }

        this.ultimaX = this.getX();
        this.ultimaZ = this.getZ();

        this.sonidosDeMotor();
    }

    protected double calcularMovimientoVertical() {
        return Math.max(this.getDeltaMovement().y - 0.08D, VELOCIDAD_CAIDA_MAXIMA);
    }

    protected boolean puedeMoverse() {
        return true;
    }

    @Override
    public float getStepHeight() {
        if (!this.onGround() || this.subioUltimoMovimiento) return 0.0F;
        return super.getStepHeight();
    }

    private void moverConduciendo() {
        Vec3 inicio = this.position();
        Vec3 deseado = this.getDeltaMovement();

        this.move(MoverType.SELF, deseado);

        Vec3 fin = this.position();
        this.subioUltimoMovimiento = fin.y - inicio.y > 1.0E-7D;

        double dx = fin.x - inicio.x;
        double dz = fin.z - inicio.z;
        double avanzo = Math.sqrt(dx * dx + dz * dz);
        double queria = deseado.horizontalDistance();

        boolean choque = this.onGround() && queria > 0.05D && avanzo < queria * AVANCE_MINIMO_CHOQUE;
        this.ticksChocando = choque ? this.ticksChocando + 1 : 0;

        if (this.ticksChocando >= TICKS_CHOQUE_PARA_FRENAR) {
            this.velocidadActual *= FRENADO_POR_CHOQUE;
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity conductor = this.getControllingPassenger();

        if (!this.esAcuatico() && this.isUnderWater()) {
            this.velocidadActual = 0.0F;
            this.subioUltimoMovimiento = false;
            this.ticksChocando = 0;
            super.travel(travelVector);
            return;
        }

        if (this.isVehicle() && conductor != null) {

            float direccion = conductor.xxa;
            float acelerador = conductor.zza;

            if (!this.estaEncendido() || !this.tieneCombustible() || !this.puedeMoverse()) {
                acelerador = 0.0F;
                this.velocidadActual *= 0.90F;
            }

            float maxima = this.getVelocidadMaxima();
            float acel = this.getAceleracion();

            if (acelerador > 0) this.velocidadActual = Mth.clamp(this.velocidadActual + acel, -maxima * 0.5F, maxima);
            else if (acelerador < 0) this.velocidadActual = Mth.clamp(this.velocidadActual - acel, -maxima * 0.5F, maxima);
            else this.velocidadActual *= 0.92F;

            if (Math.abs(this.velocidadActual) > 0.01F) {
                float giro = this.getGiro() * Math.signum(this.velocidadActual);
                this.setYRot(this.getYRot() - direccion * giro);
            }

            this.yRotO = this.getYRot();
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();

            Vec3 adelante = Vec3.directionFromRotation(0, this.getYRot()).scale(this.velocidadActual);

            this.entityData.set(GIRO_RUEDA, this.entityData.get(GIRO_RUEDA) + this.velocidadActual);

            this.setDeltaMovement(adelante.x, this.calcularMovimientoVertical(), adelante.z);
            this.moverConduciendo();
            return;
        }

        this.subioUltimoMovimiento = false;
        this.ticksChocando = 0;

        if (this.esAcuatico()) {
            Vec3 actual = this.getDeltaMovement();
            this.setDeltaMovement(actual.x * 0.85D, this.calcularMovimientoVertical(), actual.z * 0.85D);
            this.move(MoverType.SELF, this.getDeltaMovement());
            return;
        }

        super.travel(travelVector);
    }

    @Override
    protected void tickDeath() {
        if (!this.explotaAlMorir()) {
            super.tickDeath();
            return;
        }

        if (this.level().isClientSide() || this.isRemoved()) return;
        if (!(this.level() instanceof ServerLevel nivel)) return;

        if (this.exploto) {
            tickChatarra(nivel);
            return;
        }

        if (this.ticksExplotando == 0) {
            this.ejectPassengers();
        }

        this.ticksExplotando++;

        if (ARDE_MIENTRAS_EXPLOTA) {
            arder(nivel);
        }

        int intervalo = Math.max(1, TICKS_ENTRE_EXPLOSIONES);
        int deEfecto = Math.max(0, EXPLOSIONES_DE_EFECTO);

        if (this.ticksExplotando <= deEfecto * intervalo) {
            if ((this.ticksExplotando - 1) % intervalo == 0) {
                explosionDeEfecto(nivel);
            }
            return;
        }

        Level.ExplosionInteraction tipo = EXPLOSION_FINAL_ROMPE_BLOQUES
                ? Level.ExplosionInteraction.TNT
                : Level.ExplosionInteraction.NONE;

        nivel.explode(this, this.getX(), this.getY(0.5D), this.getZ(),
                POTENCIA_EXPLOSION_FINAL, EXPLOSION_FINAL_PRENDE_FUEGO, tipo);

        particulas(nivel, ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(0.5D), this.getZ(),
                60, 1.2D, 0.8D, 1.2D, 0.08D);
        particulas(nivel, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY(0.5D), this.getZ(),
                12, 0.8D, 0.4D, 0.8D, 0.03D);

        if (!QUEDA_LA_CHATARRA) {
            this.remove(RemovalReason.KILLED);
            return;
        }

        this.exploto = true;
        this.ticksArdiendo = 0;
        this.ticksApagado = 0;
        this.setArdiendo(true);
    }

    private void tickChatarra(ServerLevel nivel) {
        if (this.estaArdiendo()) {
            this.ticksArdiendo++;
            humoDeChatarra(nivel);

            boolean agua = this.isInWaterOrBubble() || (LA_LLUVIA_LO_APAGA && this.isInWaterRainOrBubble());
            boolean seAcabo = MINUTOS_MAXIMOS_ARDIENDO > 0 && this.ticksArdiendo >= MINUTOS_MAXIMOS_ARDIENDO * 1200;

            if (agua || seAcabo) {
                apagar();
            }
            return;
        }

        this.ticksApagado++;

        if (this.ticksApagado <= SEGUNDOS_HUMEANDO * 20 && this.ticksApagado % 4 == 0) {
            particulas(nivel, ParticleTypes.SMOKE, this.getRandomX(0.5D), this.getY() + this.getBbHeight() * 0.6D,
                    this.getRandomZ(0.5D), 2, 0.15D, 0.1D, 0.15D, 0.01D);
        }

        if (this.ticksApagado >= MINUTOS_PARA_DESAPARECER * 1200) {
            nivel.broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    private void humoDeChatarra(ServerLevel nivel) {
        if (this.ticksArdiendo % 3 == 0) {
            particulas(nivel, ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getY() + this.getBbHeight(),
                    this.getRandomZ(0.5D), 1, 0.2D, 0.1D, 0.2D, 0.02D);
        }

        if (this.ticksArdiendo % 12 == 0) {
            particulas(nivel, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + this.getBbHeight(),
                    this.getZ(), 1, 0.3D, 0.1D, 0.3D, 0.01D);
        }

        if (this.ticksArdiendo % 30 == 1) {
            nivel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.5F, 0.8F + this.random.nextFloat() * 0.3F);
        }
    }

    public void apagar() {
        if (!this.estaArdiendo()) return;

        this.setArdiendo(false);
        this.ticksApagado = 0;

        if (this.level() instanceof ServerLevel nivel) {
            nivel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            particulas(nivel, ParticleTypes.CLOUD, this.getX(), this.getY(0.6D), this.getZ(),
                    25, 0.6D, 0.4D, 0.6D, 0.02D);
        }
    }

    @Override
    public boolean displayFireAnimation() {
        return super.displayFireAnimation() || this.estaArdiendo();
    }

    @Override
    public void kill() {
        if (this.isDeadOrDying()) {
            this.remove(RemovalReason.KILLED);
            return;
        }
        super.kill();
    }

    private void explosionDeEfecto(ServerLevel nivel) {
        double x = this.getRandomX(0.6D);
        double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
        double z = this.getRandomZ(0.6D);

        particulas(nivel, ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        particulas(nivel, ParticleTypes.FLAME, x, y, z, 45, 0.5D, 0.5D, 0.5D, 0.15D);
        particulas(nivel, ParticleTypes.LARGE_SMOKE, x, y, z, 35, 0.8D, 0.6D, 0.8D, 0.06D);
        particulas(nivel, ParticleTypes.LAVA, x, y, z, 14, 0.4D, 0.4D, 0.4D, 0.0D);

        float tono = (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F;
        nivel.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0F, tono);
    }

    private void arder(ServerLevel nivel) {
        if (this.ticksExplotando % 2 == 0) {
            double x = this.getRandomX(0.5D);
            double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
            double z = this.getRandomZ(0.5D);

            particulas(nivel, ParticleTypes.FLAME, x, y, z, 3, 0.15D, 0.15D, 0.15D, 0.02D);
            particulas(nivel, ParticleTypes.LARGE_SMOKE, x, y + 0.3D, z, 2, 0.2D, 0.2D, 0.2D, 0.03D);
        }

        if (this.ticksExplotando % 10 == 1) {
            nivel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.5F, 1.0F);
        }
    }

    private static void particulas(ServerLevel nivel, ParticleOptions tipo, double x, double y, double z,
                                   int cantidad, double dx, double dy, double dz, double velocidad) {
        double limite = DISTANCIA_EFECTOS * DISTANCIA_EFECTOS;

        for (ServerPlayer jugador : nivel.players()) {
            if (jugador.distanceToSqr(x, y, z) > limite) continue;
            nivel.sendParticles(jugador, tipo, true, x, y, z, cantidad, dx, dy, dz, velocidad);
        }
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public boolean showVehicleHealth() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState estado) {
    }

    @Override
    public boolean canFreeze() {
        return false;
    }
}