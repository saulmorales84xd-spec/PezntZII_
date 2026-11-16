package net.saullmc.pezntz.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.client.DropCliente;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DropWaypointOverlay {

    public static final ResourceLocation TEXTURA =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/item/marcador_drop.png");

    public static final int TEXTURA_ANCHO = 16;
    public static final int TEXTURA_ALTO = 16;

    public static final boolean TAMANIO_FIJO_EN_EL_MUNDO = true;

    public static final float BLOQUES_POR_PIXEL = 1.0F / 16.0F;

    public static final boolean NO_ACHICAR_DE_LEJOS = true;

    public static final boolean NO_CRECER_DE_CERCA = false;

    public static final double DISTANCIA_TAMANIO_NORMAL = 12.0D;

    public static final float ESCALA_ICONO = 0.6F;

    public static final float ESCALA_TEXTO = 0.6F;

    public static final float ESCALA_NOMBRE = 1.0F;
    public static final float ESCALA_DISTANCIA = 1.0F;
    public static final float ESCALA_CONTADOR = 1.0F;

    public static final double SEPARACION_HITBOX = 0.3D;

    public static final float ICONO_OFFSET_X = 0.0F;
    public static final float ICONO_OFFSET_Y = 0.0F;

    public static final float TEXTO_OFFSET_X = 0.0F;
    public static final float TEXTO_OFFSET_Y = 0.0F;

    public static final float HUECO_TRAS_MARCA = 3.0F;
    public static final float HUECO_ENTRE_LINEAS = 1.0F;

    public static final boolean TEXTO_DEBAJO = true;

    public static final boolean A_TRAVES_DE_PAREDES = true;
    public static final boolean OCULTAR_CON_F1 = true;

    public static final float OPACIDAD_ICONO = 0.6F;

    public static final float OPACIDAD_TEXTO = 0.6F;

    public static final boolean OPACO_AL_MIRARLO = true;

    public static final float OPACIDAD_ICONO_MIRANDO = 1.0F;

    public static final float OPACIDAD_TEXTO_MIRANDO = 1.0F;

    public static final float MARGEN_MIRA = 2.0F;

    public static final float TRANSICION_SEGUNDOS = 0.15F;

    public static final String NOMBRE = "Airdrop";

    /** true = el nombre lleva el numero del drop: "Airdrop 1", "Airdrop 2"... */
    public static final boolean NUMERO_EN_NOMBRE = true;

    /** true = si varios drops quedan encimados en la pantalla, se acomodan uno al lado del otro. */
    public static final boolean SEPARAR_SI_SE_ENCIMAN = true;

    /** Separacion entre drops acomodados (pixeles de la marca). */
    public static final float HUECO_ENTRE_ENCIMADOS = 4.0F;

    public static final boolean MOSTRAR_NOMBRE = true;
    public static final boolean MOSTRAR_DISTANCIA = true;
    public static final boolean MOSTRAR_CONTADOR = true;

    public static final int DECIMALES_DISTANCIA = 1;

    public static final String SUFIJO_DISTANCIA = " m";

    public static final int COLOR_NOMBRE = 0xFFFFFFFF;
    public static final int COLOR_DISTANCIA = 0xFFFFFFFF;
    public static final int COLOR_CONTADOR = 0xFFFFFFFF;

    public static final boolean SOMBRA_TEXTO = false;

    private static final double DISTANCIA_DIBUJO = 48.0D;

    private static final int LUZ_TOTAL = 15728880;

    private record Linea(String texto, int color, float escala) {
    }

    /** Todo lo que hace falta para dibujar un drop, calculado antes de dibujar para poder ordenarlos. */
    private static final class Marca {
        int id;
        int numero;
        double profundidad;
        Vec3 dibujo;
        float pixel;
        List<Linea> lineas;
        float anchoIcono;
        float altoIcono;
        float altoTexto;
        float hueco;
        float total;

        float izq;
        float der;
        float sup;
        float inf;

        double centroX;
        double centroY;
        double tamanio;

        float corrimiento = 0.0F;

        double izquierda() {
            return this.centroX + (this.izq + this.corrimiento) * this.tamanio;
        }

        double derecha() {
            return this.centroX + (this.der + this.corrimiento) * this.tamanio;
        }

        double arriba() {
            return this.centroY - this.sup * this.tamanio;
        }

        double abajo() {
            return this.centroY - this.inf * this.tamanio;
        }
    }

    private static final Map<Integer, Float> ENFOQUE = new HashMap<>();

    private static long ultimoCuadro = 0L;

    @SubscribeEvent
    public static void alRenderizar(RenderLevelStageEvent evento) {
        if (evento.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (OCULTAR_CON_F1 && mc.options.hideGui) return;

        Map<Integer, DropCliente.Dato> drops = DropCliente.activos();
        if (drops.isEmpty()) return;

        Camera camara = evento.getCamera();
        Vec3 ojo = camara.getPosition();
        Vector3f mira = camara.getLookVector();

        float m11 = evento.getProjectionMatrix().m11();
        if (!(m11 > 0.0F)) m11 = (float) (1.0D / Math.tan(Math.toRadians(35.0D)));

        Vector3f arriba = camara.getUpVector();
        Vector3f izquierda = camara.getLeftVector();

        int altoGui = Math.max(1, mc.getWindow().getGuiScaledHeight());

        float partialTick = evento.getPartialTick();

        PoseStack pose = evento.getPoseStack();
        MultiBufferSource.BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        Font fuente = mc.font;

        long ahora = System.nanoTime();
        float pasado = ultimoCuadro == 0L ? 0.0F : Math.min(0.1F, (ahora - ultimoCuadro) / 1.0E9F);
        ultimoCuadro = ahora;

        ENFOQUE.keySet().retainAll(drops.keySet());

        PoseStack vista = RenderSystem.getModelViewStack();
        vista.pushPose();
        vista.setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        boolean habiaProfundidad = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        if (A_TRAVES_DE_PAREDES) RenderSystem.disableDepthTest();

        List<Marca> marcas = new ArrayList<>();

        for (Map.Entry<Integer, DropCliente.Dato> entrada : drops.entrySet()) {
            Vec3 ancla = DropCliente.techo(entrada.getKey(), entrada.getValue(), partialTick)
                    .add(0.0D, SEPARACION_HITBOX, 0.0D);

            Marca marca = preparar(mc, fuente, ojo, mira, arriba, izquierda, m11, altoGui,
                    ancla, entrada.getKey(), entrada.getValue());
            if (marca != null) marcas.add(marca);
        }

        if (SEPARAR_SI_SE_ENCIMAN) acomodar(marcas);

        Marca enfocada = laQueMiras(marcas);

        marcas.sort((a, b) -> Double.compare(b.profundidad, a.profundidad));
        if (enfocada != null) {
            marcas.remove(enfocada);
            marcas.add(enfocada);
        }

        for (Marca marca : marcas) {
            float mirando = OPACO_AL_MIRARLO ? suavizar(marca.id, marca == enfocada ? 1.0F : 0.0F, pasado) : 0.0F;
            dibujar(pose, buffers, fuente, camara, marca, mirando);
        }

        buffers.endBatch();

        if (habiaProfundidad) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }

        vista.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    @Nullable
    private static Marca preparar(Minecraft mc, Font fuente, Vec3 ojo, Vector3f mira, Vector3f arriba,
                                  Vector3f izquierda, float m11, int altoGui, Vec3 ancla, int id,
                                  DropCliente.Dato dato) {

        Vec3 rel = ancla.subtract(ojo);
        double distancia = rel.length();
        if (distancia < 1.0E-3D) return null;

        double profundidad = rel.x * mira.x() + rel.y * mira.y() + rel.z * mira.z();
        if (profundidad <= 0.05D) return null;

        double factor = Math.min(distancia, DISTANCIA_DIBUJO) / distancia;

        Marca marca = new Marca();
        marca.id = id;
        marca.numero = dato.numero();
        marca.profundidad = profundidad;
        marca.dibujo = rel.scale(factor);

        marca.pixel = TAMANIO_FIJO_EN_EL_MUNDO
                ? (float) (BLOQUES_POR_PIXEL * factor * ajusteDeTamanio(profundidad))
                : (float) (2.0D * profundidad * factor / (m11 * altoGui));
        if (marca.pixel <= 0.0F) return null;

        List<Linea> lineas = new ArrayList<>();

        if (MOSTRAR_NOMBRE && !NOMBRE.isEmpty()) {
            String nombre = NUMERO_EN_NOMBRE && dato.numero() > 0 ? NOMBRE + " " + dato.numero() : NOMBRE;
            lineas.add(new Linea(nombre, COLOR_NOMBRE, ESCALA_NOMBRE));
        }

        if (MOSTRAR_DISTANCIA) {
            double metros = mc.player.position().distanceTo(ancla);
            String texto = String.format(Locale.ROOT, "%." + Math.max(0, DECIMALES_DISTANCIA) + "f", metros);
            lineas.add(new Linea(texto + SUFIJO_DISTANCIA, COLOR_DISTANCIA, ESCALA_DISTANCIA));
        }

        if (MOSTRAR_CONTADOR) {
            int ticks = (int) Math.max(0L, dato.tiempoApertura() - mc.level.getGameTime());
            if (ticks > 0) lineas.add(new Linea(formatear(ticks), COLOR_CONTADOR, ESCALA_CONTADOR));
        }

        marca.lineas = lineas;
        marca.anchoIcono = TEXTURA_ANCHO * ESCALA_ICONO;
        marca.altoIcono = TEXTURA_ALTO * ESCALA_ICONO;

        float altoTexto = 0.0F;
        float anchoTexto = 0.0F;
        for (int i = 0; i < lineas.size(); i++) {
            Linea linea = lineas.get(i);
            altoTexto += fuente.lineHeight * ESCALA_TEXTO * linea.escala();
            if (i > 0) altoTexto += HUECO_ENTRE_LINEAS;
            anchoTexto = Math.max(anchoTexto, fuente.width(linea.texto()) * ESCALA_TEXTO * linea.escala());
        }

        marca.altoTexto = altoTexto;
        marca.hueco = lineas.isEmpty() ? 0.0F : HUECO_TRAS_MARCA;
        marca.total = marca.altoIcono + marca.hueco + altoTexto;

        float iconoY = TEXTO_DEBAJO ? -marca.total : -marca.total + altoTexto + marca.hueco;
        float textoY = TEXTO_DEBAJO ? -marca.total + marca.altoIcono + marca.hueco : -marca.total;

        marca.izq = -marca.anchoIcono / 2.0F + ICONO_OFFSET_X;
        marca.der = marca.izq + marca.anchoIcono;
        marca.sup = iconoY + ICONO_OFFSET_Y;
        marca.inf = marca.sup + marca.altoIcono;

        if (!lineas.isEmpty()) {
            marca.izq = Math.min(marca.izq, -anchoTexto / 2.0F + TEXTO_OFFSET_X);
            marca.der = Math.max(marca.der, anchoTexto / 2.0F + TEXTO_OFFSET_X);
            marca.sup = Math.min(marca.sup, textoY + TEXTO_OFFSET_Y);
            marca.inf = Math.max(marca.inf, textoY + TEXTO_OFFSET_Y + altoTexto);
        }

        double derechaRel = -(rel.x * izquierda.x() + rel.y * izquierda.y() + rel.z * izquierda.z());
        double altoRel = rel.x * arriba.x() + rel.y * arriba.y() + rel.z * arriba.z();

        marca.centroX = derechaRel / profundidad;
        marca.centroY = altoRel / profundidad;
        marca.tamanio = marca.pixel / (profundidad * factor);

        return marca;
    }

    /** Si dos o mas drops se tapan en la pantalla, los pone en fila (ordenados por numero) sin encimarse. */
    private static void acomodar(List<Marca> marcas) {
        if (marcas.size() < 2) return;

        for (int vuelta = 0; vuelta < 4; vuelta++) {
            int[] grupo = new int[marcas.size()];
            for (int i = 0; i < grupo.length; i++) grupo[i] = i;

            boolean alguno = false;
            for (int i = 0; i < marcas.size(); i++) {
                for (int j = i + 1; j < marcas.size(); j++) {
                    if (!seEnciman(marcas.get(i), marcas.get(j))) continue;

                    unir(grupo, i, j);
                    alguno = true;
                }
            }
            if (!alguno) return;

            Map<Integer, List<Marca>> grupos = new HashMap<>();
            for (int i = 0; i < marcas.size(); i++) {
                grupos.computeIfAbsent(raiz(grupo, i), k -> new ArrayList<>()).add(marcas.get(i));
            }

            for (List<Marca> juntos : grupos.values()) {
                if (juntos.size() < 2) continue;

                juntos.sort((a, b) -> a.numero != b.numero
                        ? Integer.compare(a.numero, b.numero)
                        : Integer.compare(a.id, b.id));

                double centro = 0.0D;
                double ancho = 0.0D;
                for (int i = 0; i < juntos.size(); i++) {
                    Marca m = juntos.get(i);
                    centro += m.izquierda() + m.derecha();
                    ancho += (m.der - m.izq) * m.tamanio;
                    if (i > 0) ancho += HUECO_ENTRE_ENCIMADOS * m.tamanio;
                }
                centro /= juntos.size() * 2.0D;

                double x = centro - ancho / 2.0D;
                for (int i = 0; i < juntos.size(); i++) {
                    Marca m = juntos.get(i);
                    if (i > 0) x += HUECO_ENTRE_ENCIMADOS * m.tamanio;

                    double nuevaIzquierda = x;
                    m.corrimiento = (float) ((nuevaIzquierda - m.centroX) / m.tamanio - m.izq);

                    x += (m.der - m.izq) * m.tamanio;
                }
            }
        }
    }

    private static boolean seEnciman(Marca a, Marca b) {
        return a.izquierda() < b.derecha() && b.izquierda() < a.derecha()
                && a.abajo() < b.arriba() && b.abajo() < a.arriba();
    }

    private static int raiz(int[] grupo, int i) {
        while (grupo[i] != i) {
            grupo[i] = grupo[grupo[i]];
            i = grupo[i];
        }
        return i;
    }

    private static void unir(int[] grupo, int a, int b) {
        grupo[raiz(grupo, a)] = raiz(grupo, b);
    }

    /** El drop que tiene la mira encima; si hay varios, el que tenga el centro mas cerca de la mira. */
    @Nullable
    private static Marca laQueMiras(List<Marca> marcas) {
        Marca mejor = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Marca m : marcas) {
            double margen = MARGEN_MIRA * m.tamanio;

            if (m.izquierda() - margen > 0.0D || m.derecha() + margen < 0.0D) continue;
            if (m.abajo() - margen > 0.0D || m.arriba() + margen < 0.0D) continue;

            double cx = (m.izquierda() + m.derecha()) / 2.0D;
            double cy = (m.arriba() + m.abajo()) / 2.0D;
            double distancia = cx * cx + cy * cy;

            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejor = m;
            }
        }

        return mejor;
    }

    private static void dibujar(PoseStack pose, MultiBufferSource buffers, Font fuente, Camera camara,
                                Marca marca, float mirando) {

        float alfaIcono = OPACIDAD_ICONO + (OPACIDAD_ICONO_MIRANDO - OPACIDAD_ICONO) * mirando;
        float alfaTexto = OPACIDAD_TEXTO + (OPACIDAD_TEXTO_MIRANDO - OPACIDAD_TEXTO) * mirando;

        pose.pushPose();
        pose.translate(marca.dibujo.x, marca.dibujo.y, marca.dibujo.z);
        pose.mulPose(camara.rotation());
        pose.scale(-marca.pixel, -marca.pixel, marca.pixel);
        pose.translate(marca.corrimiento, 0.0F, 0.0F);

        float y = -marca.total;

        if (TEXTO_DEBAJO) {
            icono(pose, buffers, marca.anchoIcono, marca.altoIcono, y, alfaIcono);
            y += marca.altoIcono + marca.hueco;
            textos(pose, buffers, fuente, marca.lineas, y, alfaTexto);
        } else {
            textos(pose, buffers, fuente, marca.lineas, y, alfaTexto);
            y += marca.altoTexto + marca.hueco;
            icono(pose, buffers, marca.anchoIcono, marca.altoIcono, y, alfaIcono);
        }

        pose.popPose();
    }

    private static double ajusteDeTamanio(double profundidad) {
        if (DISTANCIA_TAMANIO_NORMAL <= 0.0D) return 1.0D;

        double proporcion = profundidad / DISTANCIA_TAMANIO_NORMAL;

        if (NO_ACHICAR_DE_LEJOS && proporcion > 1.0D) return proporcion;
        if (NO_CRECER_DE_CERCA && proporcion < 1.0D) return proporcion;

        return 1.0D;
    }

    private static float suavizar(int id, float objetivo, float pasado) {
        if (TRANSICION_SEGUNDOS <= 0.0F) {
            ENFOQUE.put(id, objetivo);
            return objetivo;
        }

        float actual = ENFOQUE.getOrDefault(id, objetivo);
        float paso = pasado / TRANSICION_SEGUNDOS;

        if (actual < objetivo) actual = Math.min(objetivo, actual + paso);
        else if (actual > objetivo) actual = Math.max(objetivo, actual - paso);

        ENFOQUE.put(id, actual);
        return actual;
    }

    private static void icono(PoseStack pose, MultiBufferSource buffers, float ancho, float alto, float y,
                              float opacidad) {
        RenderType tipo = A_TRAVES_DE_PAREDES ? RenderType.textSeeThrough(TEXTURA) : RenderType.text(TEXTURA);
        VertexConsumer vc = buffers.getBuffer(tipo);

        Matrix4f m = pose.last().pose();

        float x0 = -ancho / 2.0F + ICONO_OFFSET_X;
        float x1 = x0 + ancho;
        float y0 = y + ICONO_OFFSET_Y;
        float y1 = y0 + alto;

        int a = Math.max(0, Math.min(255, Math.round(opacidad * 255.0F)));

        vc.vertex(m, x0, y0, 0.0F).color(255, 255, 255, a).uv(0.0F, 0.0F).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x0, y1, 0.0F).color(255, 255, 255, a).uv(0.0F, 1.0F).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x1, y1, 0.0F).color(255, 255, 255, a).uv(1.0F, 1.0F).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x1, y0, 0.0F).color(255, 255, 255, a).uv(1.0F, 0.0F).uv2(LUZ_TOTAL).endVertex();
    }

    private static void textos(PoseStack pose, MultiBufferSource buffers, Font fuente, List<Linea> lineas, float y,
                               float opacidad) {
        Font.DisplayMode modo = A_TRAVES_DE_PAREDES ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL;

        for (Linea linea : lineas) {
            float escala = ESCALA_TEXTO * linea.escala();
            float ancho = fuente.width(linea.texto()) * escala;

            pose.pushPose();
            pose.translate(-ancho / 2.0F + TEXTO_OFFSET_X, y + TEXTO_OFFSET_Y, 0.0F);
            pose.scale(escala, escala, escala);

            fuente.drawInBatch(linea.texto(), 0.0F, 0.0F, conAlfa(linea.color(), opacidad), SOMBRA_TEXTO,
                    pose.last().pose(), buffers, modo, 0, LUZ_TOTAL);

            pose.popPose();

            y += fuente.lineHeight * escala + HUECO_ENTRE_LINEAS;
        }
    }

    private static int conAlfa(int color, float opacidad) {
        int a = Math.max(26, Math.min(255, Math.round(opacidad * 255.0F)));
        return (a << 24) | (color & 0xFFFFFF);
    }

    private static String formatear(int ticks) {
        int segundos = (ticks + 19) / 20;
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }
}