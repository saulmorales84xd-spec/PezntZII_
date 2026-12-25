package net.saullmc.pezntz.client.sonido;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.saullmc.pezntz.entity.custom.VehiculoBase;
import net.saullmc.pezntz.sound.ModSounds;

public class SonidoVehiculo extends AbstractTickableSoundInstance {

    public static final float VOLUMEN_MOTOR = 1.0F;
    public static final float VOLUMEN_MOTOR_PARADO = 0.55F;
    public static final float TONO_MOTOR_PARADO = 0.8F;
    public static final float TONO_MOTOR_MAXIMO = 1.75F;

    public static final float VOLUMEN_BICICLETA = 0.6F;
    public static final float TONO_BICICLETA_LENTA = 0.75F;
    public static final float TONO_BICICLETA_RAPIDA = 1.45F;

    public static final float SUBIDA_VOLUMEN = 0.08F;
    public static final float BAJADA_VOLUMEN = 0.05F;
    public static final float SUAVIZADO_TONO = 0.15F;

    private final VehiculoBase vehiculo;
    private final boolean bicicleta;
    private final float tonoBase;
    private int espera;
    private float nivel;
    private float revoluciones;

    public SonidoVehiculo(VehiculoBase vehiculo, boolean bicicleta, float tonoBase, int espera) {
        super(bicicleta ? ModSounds.BICICLETA_CADENA.get() : ModSounds.VEHICULO_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.vehiculo = vehiculo;
        this.bicicleta = bicicleta;
        this.tonoBase = tonoBase;
        this.espera = espera;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.pitch = bicicleta ? TONO_BICICLETA_LENTA : TONO_MOTOR_PARADO * tonoBase;
        this.x = vehiculo.getX();
        this.y = vehiculo.getY();
        this.z = vehiculo.getZ();
    }

    @Override
    public boolean canPlaySound() {
        return !this.vehiculo.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.vehiculo.isRemoved() || !this.vehiculo.isAlive()) {
            this.stop();
            return;
        }

        this.x = this.vehiculo.getX();
        this.y = this.vehiculo.getY();
        this.z = this.vehiculo.getZ();

        double dx = this.vehiculo.getX() - this.vehiculo.xo;
        double dz = this.vehiculo.getZ() - this.vehiculo.zo;
        float rapidez = (float) Math.sqrt(dx * dx + dz * dz);
        float proporcion = Mth.clamp(rapidez / Math.max(0.05F, this.vehiculo.getVelocidadMaxima()), 0.0F, 1.0F);
        this.revoluciones += (proporcion - this.revoluciones) * SUAVIZADO_TONO;

        boolean activo;
        float objetivo;
        if (this.bicicleta) {
            activo = rapidez > 0.01F;
            objetivo = activo ? VOLUMEN_BICICLETA * (0.35F + 0.65F * this.revoluciones) : 0.0F;
            this.pitch = Mth.lerp(this.revoluciones, TONO_BICICLETA_LENTA, TONO_BICICLETA_RAPIDA);
        } else {
            activo = this.vehiculo.estaEncendido() && this.vehiculo.tieneCombustible();
            if (this.espera > 0) {
                this.espera--;
                objetivo = 0.0F;
            } else {
                objetivo = activo ? Mth.lerp(this.revoluciones, VOLUMEN_MOTOR_PARADO, VOLUMEN_MOTOR) : 0.0F;
            }
            this.pitch = Mth.lerp(this.revoluciones, TONO_MOTOR_PARADO, TONO_MOTOR_MAXIMO) * this.tonoBase;
        }

        if (this.nivel < objetivo) {
            this.nivel = Math.min(objetivo, this.nivel + SUBIDA_VOLUMEN);
        } else {
            this.nivel = Math.max(objetivo, this.nivel - BAJADA_VOLUMEN);
        }
        this.volume = this.nivel;

        if (!activo && this.nivel <= 0.0F && this.espera <= 0) {
            this.stop();
        }
    }
}