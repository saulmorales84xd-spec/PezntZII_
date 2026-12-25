package net.saullmc.pezntz.entity.client.vanilla;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Zombie;

import java.util.Map;
import java.util.WeakHashMap;

public final class AnimacionZombie {

    public static final boolean ACTIVA = true;

    public static final float JOROBA = 0.28F;
    public static final float JOROBA_CAMINANDO = 0.08F;
    public static final float JOROBA_PERSIGUIENDO = 0.08F;
    public static final float CUELLO_ADELANTE = 1.8F;
    public static final float CUELLO_ABAJO = 1.6F;
    public static final float HOMBROS_CAIDOS = 0.3F;
    public static final float CABEZA_AGACHADA = 0.20F;

    public static final float BRAZOS_ABAJO = -0.10F;
    public static final float BRAZOS_ARRIBA = -1.35F;
    public static final float BRAZOS_ARRIBA_PERSIGUIENDO = -1.52F;
    public static final boolean BRAZOS_ARRIBA_AL_PERSEGUIR = true;
    public static final float TIEMPO_SUBIR_BRAZOS = 4.0F;
    public static final float TIEMPO_BAJAR_BRAZOS = 9.0F;
    public static final float ESPERA_BAJAR_BRAZOS = 10.0F;
    public static final float VAIVEN_BRAZOS = 0.14F;
    public static final float ASIMETRIA_BRAZOS = 0.08F;

    public static final float ZANCADA = 0.85F;
    public static final float REBOTE = 0.8F;
    public static final float GIRO_TORSO = 0.14F;
    public static final float BALANCEO = 0.07F;
    public static final float CABECEO = 0.10F;

    public static final float RESPIRACION = 0.45F;
    public static final float VELOCIDAD_REPOSO = 0.06F;

    public static final float EMBESTIDA = 0.24F;

    public static final boolean ESPASMOS = true;
    public static final float FUERZA_ESPASMO = 0.35F;

    private static final float ANDAR_NORMAL = 0.45F;
    private static final float UMBRAL_ANDAR = 0.15F;
    private static final float UMBRAL_PARAR = 0.06F;
    private static final float TIEMPO_PERSECUCION = 6.0F;
    private static final float PERIODO_ESPASMO = 140.0F;
    private static final float DURACION_ESPASMO = 9.0F;

    private static final Map<Zombie, Estado> ESTADOS = new WeakHashMap<>();

    private AnimacionZombie() {
    }

    public static void animar(HumanoidModel<?> m, Zombie zombie, float limbSwing, float limbSwingAmount,
                              float ageInTicks) {
        m.body.z = 0.0F;
        m.body.zRot = 0.0F;
        m.head.z = 0.0F;
        m.head.zRot = 0.0F;

        if (!ACTIVA || m.riding || m.swimAmount > 0.0F) {
            m.hat.copyFrom(m.head);
            return;
        }

        Estado e = actualizar(zombie, limbSwingAmount, ageInTicks);
        float persigue = suave(e.persecucion);

        float paso = limbSwing * 0.6662F;
        float andar = Mth.clamp(limbSwingAmount / ANDAR_NORMAL, 0.0F, 1.0F);
        float quieto = 1.0F - andar;
        float t = ageInTicks + (zombie.getId() & 127) * 13.0F;
        float r = t * VELOCIDAD_REPOSO;
        float respiro = (Mth.sin(r * 2.0F) + 1.0F) * 0.5F;
        float lado = (zombie.getId() & 1) == 0 ? 1.0F : -1.0F;

        float golpe = Mth.sin(m.attackTime * (float) Math.PI);
        float golpeInicio = Mth.sin((1.0F - (1.0F - m.attackTime) * (1.0F - m.attackTime)) * (float) Math.PI);
        float brazos = Math.max(suave(e.brazos), golpeInicio);

        float inclinacion = JOROBA + (JOROBA_CAMINANDO + JOROBA_PERSIGUIENDO * persigue) * andar
                + 0.03F * respiro * quieto + EMBESTIDA * golpe;
        float giro = Mth.cos(paso) * GIRO_TORSO * andar;
        float balanceo = Mth.cos(paso) * BALANCEO * andar + Mth.sin(r * 0.5F) * 0.025F * quieto;
        float bajar = Mth.abs(Mth.cos(paso)) * REBOTE * andar + respiro * RESPIRACION * quieto;

        float seno = Mth.sin(inclinacion);
        float coseno = Mth.cos(inclinacion);
        float cuelloY = 12.0F * (1.0F - coseno) + bajar;
        float cuelloZ = -12.0F * seno;

        m.body.xRot += inclinacion;
        m.body.yRot += giro;
        m.body.zRot = balanceo;
        m.body.y += cuelloY;
        m.body.z = cuelloZ;

        float escalaCabeza = m.young ? 2.0F / 3.0F : 1.0F;
        m.head.y += (cuelloY + CUELLO_ABAJO) * escalaCabeza;
        m.head.z = (cuelloZ - CUELLO_ADELANTE - golpe * 1.2F) * escalaCabeza;
        m.head.xRot += CABEZA_AGACHADA * (1.0F - persigue) + Mth.cos(paso * 2.0F) * 0.05F * andar;
        m.head.yRot += Mth.sin(r * 0.55F) * 0.12F * quieto * (1.0F - persigue);
        m.head.zRot = Mth.sin(paso) * CABECEO * andar + Mth.sin(r * 0.8F) * 0.07F * quieto;

        float tic = ESPASMOS ? espasmo(zombie.getId(), t) * (1.0F - persigue) : 0.0F;
        m.head.zRot += tic * FUERZA_ESPASMO;
        m.head.yRot += tic * FUERZA_ESPASMO * 0.5F;
        m.head.xRot -= Math.abs(tic) * FUERZA_ESPASMO * 0.4F;

        float hombroY = cuelloY + 2.0F * coseno + HOMBROS_CAIDOS;
        float hombroZ = cuelloZ + 2.0F * seno;
        float hombroX = Mth.cos(m.body.yRot) * 5.0F;
        float hombroGiro = Mth.sin(m.body.yRot) * 5.0F;
        m.rightArm.x = -hombroX;
        m.rightArm.y = hombroY;
        m.rightArm.z = hombroZ + hombroGiro;
        m.leftArm.x = hombroX;
        m.leftArm.y = hombroY;
        m.leftArm.z = hombroZ - hombroGiro;

        float altura = Mth.lerp(persigue, BRAZOS_ARRIBA, BRAZOS_ARRIBA_PERSIGUIENDO);
        float vaiven = Mth.cos(paso) * VAIVEN_BRAZOS * andar;
        float bamboleo = Mth.sin(t * 0.067F) * 0.05F;
        float asimetria = ASIMETRIA_BRAZOS * 0.5F * lado;
        float derArriba = altura - vaiven + bamboleo - asimetria;
        float izqArriba = altura + vaiven - bamboleo + asimetria;

        float columpio = Mth.cos(paso) * 0.35F * andar;
        float derAbajo = BRAZOS_ABAJO - columpio + Mth.sin(r * 1.3F + 1.1F) * 0.05F * quieto;
        float izqAbajo = BRAZOS_ABAJO + columpio + Mth.sin(r * 1.3F) * 0.05F * quieto;

        float ataque = golpe * 1.2F - golpeInicio * 0.4F;
        m.rightArm.xRot = Mth.lerp(brazos, derAbajo, derArriba) + ataque;
        m.leftArm.xRot = Mth.lerp(brazos, izqAbajo, izqArriba) + ataque;

        float cierre = (0.1F - golpe * 0.6F) * brazos;
        m.rightArm.yRot = giro - cierre;
        m.leftArm.yRot = giro + cierre;

        float apertura = Mth.lerp(brazos, 0.07F + respiro * 0.02F * quieto, Mth.cos(t * 0.09F) * 0.05F + 0.05F);
        m.rightArm.zRot = apertura;
        m.leftArm.zRot = -apertura;

        m.rightLeg.xRot *= ZANCADA;
        m.leftLeg.xRot *= ZANCADA;
        float piernas = 0.03F + 0.02F * quieto;
        m.rightLeg.zRot = piernas;
        m.leftLeg.zRot = -piernas;

        m.hat.copyFrom(m.head);
    }

    private static Estado actualizar(Zombie zombie, float limbSwingAmount, float ageInTicks) {
        Estado e = ESTADOS.computeIfAbsent(zombie, z -> new Estado());
        boolean reiniciar = Float.isNaN(e.tiempo) || ageInTicks < e.tiempo || ageInTicks - e.tiempo > 20.0F;
        float dt = reiniciar ? 0.0F : ageInTicks - e.tiempo;
        e.tiempo = ageInTicks;

        e.moviendo = limbSwingAmount > (e.moviendo ? UMBRAL_PARAR : UMBRAL_ANDAR);
        if (e.moviendo) {
            e.quieto = 0.0F;
        } else {
            e.quieto = reiniciar ? ESPERA_BAJAR_BRAZOS : e.quieto + dt;
        }

        boolean persigue = zombie.isAggressive();
        float objetivoBrazos = e.moviendo || (BRAZOS_ARRIBA_AL_PERSEGUIR && persigue)
                || e.quieto < ESPERA_BAJAR_BRAZOS ? 1.0F : 0.0F;
        float objetivoPersecucion = persigue ? 1.0F : 0.0F;

        if (reiniciar) {
            e.brazos = objetivoBrazos;
            e.persecucion = objetivoPersecucion;
        } else if (dt > 0.0F) {
            float tiempo = objetivoBrazos > e.brazos ? TIEMPO_SUBIR_BRAZOS : TIEMPO_BAJAR_BRAZOS;
            e.brazos = acercar(e.brazos, objetivoBrazos, dt, tiempo);
            e.persecucion = acercar(e.persecucion, objetivoPersecucion, dt, TIEMPO_PERSECUCION);
        }
        return e;
    }

    private static float espasmo(int id, float t) {
        int ciclo = Mth.floor(t / PERIODO_ESPASMO);
        int h = mezclar(ciclo * 0x27D4EB2D + id);
        if ((h & 0xFF) > 150) {
            return 0.0F;
        }
        float inicio = ((h >>> 8) & 0xFFFF) / 65535.0F * (PERIODO_ESPASMO - DURACION_ESPASMO);
        float u = (t - ciclo * PERIODO_ESPASMO - inicio) / DURACION_ESPASMO;
        if (u < 0.0F || u >= 1.0F) {
            return 0.0F;
        }
        float forma = Mth.sin((float) Math.PI * Mth.sqrt(u));
        return ((h >>> 24) & 1) == 0 ? forma : -forma;
    }

    private static int mezclar(int x) {
        x ^= x >>> 16;
        x *= 0x7FEB352D;
        x ^= x >>> 15;
        x *= 0x846CA68B;
        x ^= x >>> 16;
        return x;
    }

    private static float acercar(float actual, float objetivo, float dt, float tiempo) {
        return actual + (objetivo - actual) * (1.0F - (float) Math.exp(-dt / tiempo));
    }

    private static float suave(float x) {
        float v = Mth.clamp(x, 0.0F, 1.0F);
        return v * v * (3.0F - 2.0F * v);
    }

    private static final class Estado {
        private float tiempo = Float.NaN;
        private float brazos;
        private float persecucion;
        private float quieto;
        private boolean moviendo;
    }
}