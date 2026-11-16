package net.saullmc.pezntz.client.hud;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DamageNumbers {

    /** Cuanto dura cada numero (ticks, 20 = 1 segundo). */
    public static final int DURACION = 30;

    /** Ticks del final en los que se va desvaneciendo. */
    public static final int DESVANECER = 8;

    /** Ticks que tarda en crecer al aparecer (el "pop" del mod Damage Numbers). */
    public static final float ENTRADA = 4.4F;

    /** Tamano con el que empieza el pop (1.0 = sin pop). */
    public static final float ESCALA_INICIAL = 0.55F;

    /** Cuanto sube en toda su vida (bloques). 0 = se queda quieto, igual que en el mod. */
    public static final float SUBIDA = 0.3F;

    /** true = sale alrededor de donde le pegaste (donde apuntaba tu mira). */
    public static final boolean USAR_PUNTO_DE_IMPACTO = true;

    /** Si no se sabe donde le pegaste (o es curacion), sale a esta parte de la altura (0.65 = 65%). */
    public static final float ALTURA_IMPACTO = 0.65F;

    /** Que tan lejos del punto de impacto sale (bloques), al azar entre minimo y maximo. */
    public static final float RADIO_MINIMO = 0.35F;
    public static final float RADIO_MAXIMO = 0.55F;

    /** Medio circulo donde puede salir: 0 = derecha, 90 = arriba, 180 = izquierda. */
    public static final float ANGULO_MINIMO = 0.0F;
    public static final float ANGULO_MAXIMO = 180.0F;

    /** En cuantas zonas se parte ese medio circulo (3 = derecha, arriba e izquierda). */
    public static final int ZONAS = 3;

    /** true = dos golpes seguidos a la misma entidad nunca salen en la misma zona. */
    public static final boolean NO_REPETIR_LADO = true;

    /** 1.0 = el texto crece hacia afuera y no tapa a la entidad; 0.0 = centrado como en el mod. */
    public static final float TEXTO_HACIA_AFUERA = 1.0F;

    /** Cuanto se acerca a tu camara para no quedar detras de los brazos del zombie (bloques). */
    public static final float ACERCAR_A_CAMARA = 0.2F;

    public static final float ESCALA = 0.05F;

    public static final double DISTANCIA_MAXIMA = 32.0D;

    public static final int MAXIMO = 60;

    public static final int COLOR_DANIO = 0xFF5555;
    public static final int COLOR_CURACION = 0x55FF55;

    public static final int DECIMALES = 1;

    public static final boolean QUITAR_DECIMAL_CERO = true;

    public static final float ESPACIO_ANTES_DEL_PUNTO = 1.0F;

    public static final float ESPACIO_DESPUES_DEL_PUNTO = 1.0F;

    private static final List<Numero> NUMEROS = new ArrayList<>();

    private static final Map<Integer, Integer> ULTIMA_ZONA = new HashMap<>();

    private static final Random AZAR = new Random();

    private static class Numero {

        final double x;
        final double y;
        final double z;
        final String texto;
        final String entero;
        final String decimales;
        final int color;
        final float ladoX;
        final float ladoY;
        final float radio;
        final boolean propio;

        final long nacimiento;

        Numero(Vec3 impacto, String texto, int color, float angulo, float radio, boolean propio, long nacimiento) {
            this.x = impacto.x;
            this.y = impacto.y;
            this.z = impacto.z;
            this.texto = texto;

            int punto = texto.indexOf('.');
            this.entero = punto < 0 ? texto : texto.substring(0, punto);
            this.decimales = punto < 0 ? "" : texto.substring(punto + 1);
            this.color = color;
            this.ladoX = Mth.cos(angulo);
            this.ladoY = Mth.sin(angulo);
            this.radio = radio;
            this.propio = propio;
            this.nacimiento = nacimiento;
        }
    }

    public static void agregar(int entityId, float cantidad, boolean curacion) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entidad = mc.level.getEntity(entityId);
        if (entidad == null) return;

        String texto = (curacion ? "+" : "-") + formatear(cantidad);

        float radio = RADIO_MAXIMO <= RADIO_MINIMO ? RADIO_MINIMO
                : RADIO_MINIMO + AZAR.nextFloat() * (RADIO_MAXIMO - RADIO_MINIMO);

        NUMEROS.add(new Numero(
                puntoDeImpacto(mc, entidad, curacion),
                texto, curacion ? COLOR_CURACION : COLOR_DANIO,
                elegirAngulo(entityId), radio,
                entidad == mc.getCameraEntity(),
                mc.level.getGameTime()));

        while (NUMEROS.size() > MAXIMO) {
            NUMEROS.remove(0);
        }
    }

    /** Donde tu mira toca la caja de la entidad; si no la estas mirando, a ALTURA_IMPACTO de su altura. */
    private static Vec3 puntoDeImpacto(Minecraft mc, Entity entidad, boolean curacion) {
        Vec3 centro = entidad.position().add(0.0D, entidad.getBbHeight() * ALTURA_IMPACTO, 0.0D);
        if (!USAR_PUNTO_DE_IMPACTO || curacion || mc.player == null) return centro;

        Vec3 ojo = mc.player.getEyePosition();
        Vec3 lejos = ojo.add(mc.player.getViewVector(1.0F).scale(DISTANCIA_MAXIMA * 2.0D));

        return entidad.getBoundingBox().inflate(0.1D).clip(ojo, lejos).orElse(centro);
    }

    /** Angulo (radianes) dentro del medio circulo, en una zona distinta a la del golpe anterior. */
    private static float elegirAngulo(int entityId) {
        int zonas = Math.max(1, ZONAS);

        Integer anterior = ULTIMA_ZONA.get(entityId);

        int elegida;
        if (NO_REPETIR_LADO && zonas > 1 && anterior != null && anterior < zonas) {
            elegida = AZAR.nextInt(zonas - 1);
            if (elegida >= anterior) elegida++;
        } else {
            elegida = AZAR.nextInt(zonas);
        }

        if (ULTIMA_ZONA.size() > 512) ULTIMA_ZONA.clear();
        ULTIMA_ZONA.put(entityId, elegida);

        float tamanoZona = (ANGULO_MAXIMO - ANGULO_MINIMO) / zonas;
        float grados = ANGULO_MINIMO + tamanoZona * (elegida + AZAR.nextFloat());

        return grados * Mth.DEG_TO_RAD;
    }

    private static String formatear(float valor) {
        int decimales = Math.max(0, DECIMALES);
        if (decimales == 0) return Integer.toString(Math.max(1, Math.round(valor)));

        String texto = new java.math.BigDecimal(Float.toString(valor))
                .setScale(decimales, java.math.RoundingMode.HALF_UP)
                .toPlainString();

        if (QUITAR_DECIMAL_CERO && texto.indexOf('.') >= 0) {
            texto = texto.replaceAll("0+$", "");
            if (texto.endsWith(".")) texto = texto.substring(0, texto.length() - 1);
        }

        return texto;
    }

    public static void limpiar() {
        NUMEROS.clear();
        ULTIMA_ZONA.clear();
    }

    private static float suave(float valor) {
        float x = Mth.clamp(valor, 0.0F, 1.0F);
        return x * x * x * (x * (x * 6.0F - 15.0F) + 10.0F);
    }

    private static float salidaCubica(float valor) {
        float inverso = 1.0F - Mth.clamp(valor, 0.0F, 1.0F);
        return 1.0F - inverso * inverso * inverso;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        if (NUMEROS.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Camera camara = event.getCamera();
        Vec3 origen = camara.getPosition();

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Font font = mc.font;

        float parcial = event.getPartialTick();

        long ahora = mc.level.getGameTime();
        NUMEROS.removeIf(n -> ahora - n.nacimiento > DURACION);

        boolean primeraPersona = mc.options.getCameraType().isFirstPerson();

        for (Numero numero : NUMEROS) {
            if (numero.propio && primeraPersona) continue;

            float edad = (ahora - numero.nacimiento) + parcial;
            float avance = Mth.clamp(edad / DURACION, 0.0F, 1.0F);
            float entrada = ENTRADA <= 0.0F ? 1.0F : Mth.clamp(edad / ENTRADA, 0.0F, 1.0F);

            double x = numero.x - origen.x;
            double y = numero.y + SUBIDA * avance - origen.y;
            double z = numero.z - origen.z;

            double distancia = Math.sqrt(x * x + y * y + z * z);
            if (distancia > DISTANCIA_MAXIMA) continue;

            float alpha = suave((DURACION - edad) / Math.max(1.0F, DESVANECER))
                    * salidaCubica(entrada * 1.6F)
                    * suave((float) ((distancia - 0.12D) / 0.28D));
            if (alpha <= 0.02F) continue;

            float pop = ESCALA_INICIAL + (1.0F - ESCALA_INICIAL) * salidaCubica(entrada);
            float acercar = (float) Math.min(ACERCAR_A_CAMARA, distancia * 0.25D);

            poseStack.pushPose();
            poseStack.translate(x, y, z);

            poseStack.mulPose(camara.rotation());

            poseStack.translate(-numero.ladoX * numero.radio, numero.ladoY * numero.radio, -acercar);

            poseStack.scale(-ESCALA * pop, -ESCALA * pop, ESCALA * pop);

            int color = (Math.max(4, (int) (alpha * 255)) << 24) | numero.color;

            Matrix4f matriz = poseStack.last().pose();

            float anchoEntero = font.width(numero.entero);
            float anchoPunto = font.width(".");
            float anchoDecimales = font.width(numero.decimales);

            float ancho = numero.decimales.isEmpty() ? font.width(numero.texto)
                    : anchoEntero + ESPACIO_ANTES_DEL_PUNTO + anchoPunto
                    + ESPACIO_DESPUES_DEL_PUNTO + anchoDecimales;
            float alto = font.lineHeight;

            float xTexto = -ancho / 2.0F + numero.ladoX * ancho / 2.0F * TEXTO_HACIA_AFUERA;
            float yTexto = -alto / 2.0F - numero.ladoY * alto / 2.0F * TEXTO_HACIA_AFUERA;

            if (numero.decimales.isEmpty()) {
                font.drawInBatch(numero.texto, xTexto, yTexto, color, false,
                        matriz, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
            } else {
                font.drawInBatch(numero.entero, xTexto, yTexto, color, false,
                        matriz, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                xTexto += anchoEntero + ESPACIO_ANTES_DEL_PUNTO;

                font.drawInBatch(".", xTexto, yTexto, color, false,
                        matriz, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
                xTexto += anchoPunto + ESPACIO_DESPUES_DEL_PUNTO;

                font.drawInBatch(numero.decimales, xTexto, yTexto, color, false,
                        matriz, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
            }

            poseStack.popPose();
        }

        buffers.endBatch();
    }
}
