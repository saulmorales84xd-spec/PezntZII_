package net.saullmc.pezntz.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.mundo.LunaRoja;
import org.joml.Matrix4f;

/**
 * Dibuja el cielo rojo y la luna roja encima del cielo normal (antes del mundo, asi que el mundo lo tapa).
 * Solo pinta el cielo: no cambia la luz ni la niebla, la oscuridad total se queda igual.
 */
@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT)
public class LunaRojaCielo {

    /** Color del cielo justo en el horizonte (mas oscuro, se junta con la oscuridad del suelo). */
    public static final int COLOR_HORIZONTE = 0x2D0508;

    /** Color de la franja mas roja del cielo. */
    public static final int COLOR_MEDIO = 0x5A0407;

    /** Color del cielo hasta arriba. */
    public static final int COLOR_ARRIBA = 0x3A0306;

    /** Grados sobre el horizonte donde esta la franja mas roja. */
    public static final float ALTURA_COLOR_MEDIO = 22.0F;

    /** Que tanto tapa el cielo normal (1.0 = todo; un poco menos deja ver estrellas muy tenues). */
    public static final float OPACIDAD_CIELO = 0.94F;

    /** Color de la luna: roja pero no tanto (rojo rosado). */
    public static final int COLOR_LUNA = 0xF06E78;

    public static final float BRILLO_LUNA = 1.0F;

    /** Tamano de la luna (el juego usa 20). */
    public static final float TAMANIO_LUNA = 20.0F;

    /** true = la luna roja siempre se ve llena; false = con la fase que le toque esa noche. */
    public static final boolean LUNA_LLENA = true;

    /** Resplandor rojo alrededor de la luna (0 de opacidad = sin resplandor). */
    public static final int COLOR_RESPLANDOR = 0x9A1A20;
    public static final float OPACIDAD_RESPLANDOR = 0.55F;
    public static final float TAMANIO_RESPLANDOR = 70.0F;

    /** Con lluvia el cielo rojo se oscurece esta parte (0.5 = a la mitad) y la luna se tapa como siempre. */
    public static final float OSCURECER_CON_LLUVIA = 0.5F;

    /** true = los relampagos aclaran el cielo rojo un instante. */
    public static final boolean RELAMPAGOS = true;

    private static final ResourceLocation TEXTURA_LUNA = new ResourceLocation("textures/environment/moon_phases.png");

    private static final float RADIO = 50.0F;
    private static final int SEGMENTOS = 48;

    /** Alturas (grados) de los anillos del cielo: mas juntos cerca del horizonte para que el degradado sea suave. */
    private static final float[] ANILLOS = {-90.0F, -40.0F, -15.0F, -6.0F, 0.0F, 3.0F, 7.0F, 12.0F, 17.0F,
            22.0F, 30.0F, 42.0F, 56.0F, 72.0F, 90.0F};

    private static boolean activa = false;

    public static void ponerActiva(boolean valor) {
        activa = valor;
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut evento) {
        activa = false;
    }

    /** 0 = cielo normal, 1 = todo rojo. Sube desde el atardecer y baja al amanecer. */
    public static float intensidad(ClientLevel nivel, float partialTick) {
        if (!activa || nivel.dimension() != Level.OVERWORLD) return 0.0F;

        float hora = Math.floorMod(nivel.getDayTime(), 24000L) + partialTick;

        float subir = suave((hora - LunaRoja.EMPIEZA) / (float) (LunaRoja.ROJO_COMPLETO - LunaRoja.EMPIEZA));
        float bajar = 1.0F - suave((hora - LunaRoja.EMPIEZA_A_IRSE)
                / (float) (LunaRoja.TERMINA - LunaRoja.EMPIEZA_A_IRSE));

        return Mth.clamp(Math.min(subir, bajar), 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void alRenderizar(RenderLevelStageEvent evento) {
        if (evento.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel nivel = mc.level;
        if (nivel == null || mc.player == null) return;

        float partialTick = evento.getPartialTick();
        float fuerza = intensidad(nivel, partialTick);
        if (fuerza <= 0.001F) return;

        Camera camara = evento.getCamera();
        if (camara.getFluidInCamera() != FogType.NONE) return;
        if (mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS)) return;

        float lluvia = nivel.getRainLevel(partialTick);

        float destello = 0.0F;
        if (RELAMPAGOS && nivel.getSkyFlashTime() > 0) {
            destello = Mth.clamp(nivel.getSkyFlashTime() - partialTick, 0.0F, 1.0F) * 0.45F;
        }

        PoseStack pose = evento.getPoseStack();

        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        dibujarCielo(pose, fuerza, lluvia, destello);
        dibujarLuna(pose, nivel, partialTick, fuerza, lluvia);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void dibujarCielo(PoseStack pose, float fuerza, float lluvia, float destello) {
        Matrix4f matriz = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        float oscurecer = 1.0F - lluvia * OSCURECER_CON_LLUVIA;
        float alfa = OPACIDAD_CIELO * fuerza;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < ANILLOS.length - 1; i++) {
            float abajo = ANILLOS[i];
            float arriba = ANILLOS[i + 1];

            float[] colorAbajo = colorDelCielo(abajo, oscurecer, destello);
            float[] colorArriba = colorDelCielo(arriba, oscurecer, destello);

            for (int j = 0; j < SEGMENTOS; j++) {
                float giro0 = 360.0F * j / SEGMENTOS;
                float giro1 = 360.0F * (j + 1) / SEGMENTOS;

                punto(buffer, matriz, abajo, giro0, colorAbajo, alfa);
                punto(buffer, matriz, abajo, giro1, colorAbajo, alfa);
                punto(buffer, matriz, arriba, giro1, colorArriba, alfa);
                punto(buffer, matriz, arriba, giro0, colorArriba, alfa);
            }
        }

        BufferUploader.drawWithShader(buffer.end());
    }

    /** Color del cielo a cierta altura (grados): negro abajo del horizonte, rojo oscuro, franja roja y arriba. */
    private static float[] colorDelCielo(float altura, float oscurecer, float destello) {
        float[] horizonte = rgb(COLOR_HORIZONTE);
        float[] medio = rgb(COLOR_MEDIO);
        float[] arriba = rgb(COLOR_ARRIBA);

        float[] color;
        if (altura <= 0.0F) {
            float t = suave(1.0F + altura / 15.0F);
            color = mezclar(new float[]{0.0F, 0.0F, 0.0F}, horizonte, t);
        } else if (altura <= ALTURA_COLOR_MEDIO) {
            color = mezclar(horizonte, medio, suave(altura / ALTURA_COLOR_MEDIO));
        } else {
            color = mezclar(medio, arriba, suave((altura - ALTURA_COLOR_MEDIO) / (90.0F - ALTURA_COLOR_MEDIO)));
        }

        for (int k = 0; k < 3; k++) color[k] *= oscurecer;

        if (destello > 0.0F) {
            color = mezclar(color, new float[]{0.85F, 0.35F, 0.35F}, destello);
        }

        return color;
    }

    private static void punto(BufferBuilder buffer, Matrix4f matriz, float altura, float giro, float[] color,
                              float alfa) {
        float a = altura * Mth.DEG_TO_RAD;
        float g = giro * Mth.DEG_TO_RAD;

        float x = Mth.cos(a) * Mth.cos(g) * RADIO;
        float y = Mth.sin(a) * RADIO;
        float z = Mth.cos(a) * Mth.sin(g) * RADIO;

        buffer.vertex(matriz, x, y, z).color(color[0], color[1], color[2], alfa).endVertex();
    }

    private static void dibujarLuna(PoseStack pose, ClientLevel nivel, float partialTick, float fuerza,
                                    float lluvia) {
        float alfa = fuerza * (1.0F - lluvia);
        if (alfa <= 0.001F) return;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.XP.rotationDegrees(nivel.getTimeOfDay(partialTick) * 360.0F));

        Matrix4f matriz = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

        if (OPACIDAD_RESPLANDOR > 0.0F && TAMANIO_RESPLANDOR > 0.0F) {
            float[] c = rgb(COLOR_RESPLANDOR);

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

            buffer.vertex(matriz, 0.0F, -100.0F, 0.0F).color(c[0], c[1], c[2], OPACIDAD_RESPLANDOR * alfa).endVertex();
            for (int k = 0; k <= 32; k++) {
                float angulo = (float) (k * Math.PI * 2.0D / 32.0D);
                buffer.vertex(matriz, Mth.cos(angulo) * TAMANIO_RESPLANDOR, -100.0F, Mth.sin(angulo) * TAMANIO_RESPLANDOR)
                        .color(c[0], c[1], c[2], 0.0F).endVertex();
            }

            BufferUploader.drawWithShader(buffer.end());
        }

        float[] luna = rgb(COLOR_LUNA);

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TEXTURA_LUNA);
        RenderSystem.setShaderColor(luna[0] * BRILLO_LUNA, luna[1] * BRILLO_LUNA, luna[2] * BRILLO_LUNA, alfa);

        int fase = LUNA_LLENA ? 0 : nivel.getMoonPhase();
        int columna = fase % 4;
        int fila = fase / 4 % 2;

        float u0 = columna / 4.0F;
        float v0 = fila / 2.0F;
        float u1 = (columna + 1) / 4.0F;
        float v1 = (fila + 1) / 2.0F;

        float t = TAMANIO_LUNA;

        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matriz, -t, -100.0F, t).uv(u1, v1).endVertex();
        buffer.vertex(matriz, t, -100.0F, t).uv(u0, v1).endVertex();
        buffer.vertex(matriz, t, -100.0F, -t).uv(u0, v0).endVertex();
        buffer.vertex(matriz, -t, -100.0F, -t).uv(u1, v0).endVertex();
        BufferUploader.drawWithShader(buffer.end());

        pose.popPose();
    }

    private static float suave(float valor) {
        float x = Mth.clamp(valor, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float[] mezclar(float[] a, float[] b, float t) {
        return new float[]{
                a[0] + (b[0] - a[0]) * t,
                a[1] + (b[1] - a[1]) * t,
                a[2] + (b[2] - a[2]) * t
        };
    }

    private static float[] rgb(int color) {
        return new float[]{
                ((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F
        };
    }
}
