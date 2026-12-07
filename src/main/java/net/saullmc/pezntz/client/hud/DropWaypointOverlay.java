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

    public static final boolean TAMANIO_FIJO_EN_EL_MUNDO = false;

    public static final float TAMANIO_EN_PANTALLA = 1.0F;

    public static final double DISTANCIA_TAMANIO_COMPLETO = 2.0D;

    public static final float TAMANIO_LEJOS = 0.5F;

    public static final float BLOQUES_POR_PIXEL = 1.0F / 16.0F;

    public static final boolean NO_ACHICAR_DE_LEJOS = false;

    public static final boolean NO_CRECER_DE_CERCA = false;

    public static final double DISTANCIA_TAMANIO_NORMAL = 12.0D;

    public static final float ESCALA_ICONO = 1F;

    public static final float ESCALA_TEXTO = 0.7F;

    public static final float ESCALA_NOMBRE = 1.0F;
    public static final float ESCALA_DISTANCIA = 2F;
    public static final float ESCALA_CONTADOR = 1.0F;

    public static final double SEPARACION_HITBOX = 0.3D;

    public static final float ICONO_OFFSET_X = 0.0F;
    public static final float ICONO_OFFSET_Y = 0.0F;

    public static final float TEXTO_OFFSET_X = 0.0F;
    public static final float TEXTO_OFFSET_Y = 0.0F;

    public static final float HUECO_TRAS_MARCA = 2.0F;
    public static final float HUECO_ENTRE_LINEAS = 1.5F;

    public static final boolean A_TRAVES_DE_PAREDES = true;
    public static final boolean OCULTAR_CON_F1 = true;

    public static final boolean INFO_SOLO_AL_MIRAR = true;

    public static final float OPACIDAD_ICONO = 0.5F;
    public static final float OPACIDAD_ICONO_MIRANDO = 1.0F;

    public static final float OPACIDAD_TEXTO = 0.6F;

    public static final float OPACIDAD_TEXTO_MIRANDO = 1.0F;

    public static final float MARGEN_MIRA = 10.0F;

    public static final boolean FONDO = true;
    public static final int COLOR_FONDO = 0x000000;
    public static final float OPACIDAD_FONDO = 0.45F;

    public static final float FONDO_MARGEN_X = 0.7F;

    public static final boolean FONDO_PEGADO = true;
    public static final float FONDO_MARGEN_Y = 2.5F;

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

    public static final String SUFIJO_DISTANCIA = "m";

    public static final int COLOR_NOMBRE = 0xFFFFFFFF;
    public static final int COLOR_DISTANCIA = 0xFFFFFFFF;
    public static final int COLOR_CONTADOR = 0xFFFFFFFF;

    public static final boolean SOMBRA_TEXTO = false;

    private static final double DISTANCIA_DIBUJO = 48.0D;

    private static final int LUZ_TOTAL = 15728880;

    private record Linea(String texto, int color, float escala) {
    }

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
        float margenY;
        float total;

        float iconoIzq;
        float iconoDer;
        float iconoSup;
        float iconoInf;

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

        double iconoIzquierda() {
            return this.centroX + (this.iconoIzq + this.corrimiento) * this.tamanio;
        }

        double iconoDerecha() {
            return this.centroX + (this.iconoDer + this.corrimiento) * this.tamanio;
        }

        double iconoArriba() {
            return this.centroY - this.iconoSup * this.tamanio;
        }

        double iconoAbajo() {
            return this.centroY - this.iconoInf * this.tamanio;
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

        double margenMira = MARGEN_MIRA / Math.max(1.0E-3D, m11 * altoGui / 2.0D);
        Marca enfocada = laQueMiras(marcas, margenMira);

        marcas.sort((a, b) -> Double.compare(b.profundidad, a.profundidad));
        if (enfocada != null) {
            marcas.remove(enfocada);
            marcas.add(enfocada);
        }

        for (Marca marca : marcas) {
            float mirando = suavizar(marca.id, marca == enfocada ? 1.0F : 0.0F, pasado);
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
                : (float) (2.0D * profundidad * factor * TAMANIO_EN_PANTALLA * tamanioPorDistancia(distancia) / (m11 * altoGui));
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
            float escala = ESCALA_TEXTO * linea.escala();
            altoTexto += altoLinea(fuente, escala);
            if (i > 0) altoTexto += HUECO_ENTRE_LINEAS;
            anchoTexto = Math.max(anchoTexto, fuente.width(linea.texto()) * escala);
        }

        float margenX = FONDO ? FONDO_MARGEN_X : 0.0F;
        marca.margenY = FONDO ? FONDO_MARGEN_Y : 0.0F;

        marca.altoTexto = altoTexto;
        marca.hueco = lineas.isEmpty() ? 0.0F : HUECO_TRAS_MARCA;
        marca.total = marca.margenY + marca.altoIcono + marca.hueco + altoTexto + marca.margenY;

        float ancho = Math.max(marca.anchoIcono, anchoTexto) + margenX * 2.0F;
        marca.izq = -ancho / 2.0F;
        marca.der = ancho / 2.0F;
        marca.sup = -marca.total;
        marca.inf = 0.0F;

        marca.iconoIzq = -marca.anchoIcono / 2.0F + ICONO_OFFSET_X;
        marca.iconoDer = marca.iconoIzq + marca.anchoIcono;
        marca.iconoSup = -marca.total + marca.margenY + ICONO_OFFSET_Y;
        marca.iconoInf = marca.iconoSup + marca.altoIcono;

        double derechaRel = -(rel.x * izquierda.x() + rel.y * izquierda.y() + rel.z * izquierda.z());
        double altoRel = rel.x * arriba.x() + rel.y * arriba.y() + rel.z * arriba.z();

        marca.centroX = derechaRel / profundidad;
        marca.centroY = altoRel / profundidad;
        marca.tamanio = marca.pixel / (profundidad * factor);

        return marca;
    }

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

    @Nullable
    private static Marca laQueMiras(List<Marca> marcas, double margen) {
        Marca mejor = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Marca m : marcas) {
            boolean abierta = !INFO_SOLO_AL_MIRAR || ENFOQUE.getOrDefault(m.id, 0.0F) > 0.5F;

            double izq = abierta ? m.izquierda() : m.iconoIzquierda();
            double der = abierta ? m.derecha() : m.iconoDerecha();
            double arr = abierta ? m.arriba() : m.iconoArriba();
            double aba = abierta ? m.abajo() : m.iconoAbajo();

            if (izq - margen > 0.0D || der + margen < 0.0D) continue;
            if (aba - margen > 0.0D || arr + margen < 0.0D) continue;

            double cx = (m.iconoIzquierda() + m.iconoDerecha()) / 2.0D;
            double cy = (m.iconoArriba() + m.iconoAbajo()) / 2.0D;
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

        float info = INFO_SOLO_AL_MIRAR ? mirando : 1.0F;

        float alfaIcono = OPACIDAD_ICONO + (OPACIDAD_ICONO_MIRANDO - OPACIDAD_ICONO) * mirando;
        float alfaTexto = INFO_SOLO_AL_MIRAR
                ? OPACIDAD_TEXTO_MIRANDO * mirando
                : OPACIDAD_TEXTO + (OPACIDAD_TEXTO_MIRANDO - OPACIDAD_TEXTO) * mirando;
        float alfaFondo = FONDO ? OPACIDAD_FONDO * info : 0.0F;

        pose.pushPose();
        pose.translate(marca.dibujo.x, marca.dibujo.y, marca.dibujo.z);
        pose.mulPose(camara.rotation());
        pose.scale(-marca.pixel, -marca.pixel, marca.pixel);
        pose.translate(marca.corrimiento, 0.0F, 0.0F);

        if (alfaFondo > 0.004F) fondo(pose, buffers, fuente, marca, alfaFondo);

        float y = -marca.total + marca.margenY;
        icono(pose, buffers, marca.anchoIcono, marca.altoIcono, y, alfaIcono);

        if (alfaTexto >= 0.1F) {
            y += marca.altoIcono + marca.hueco;
            textos(pose, buffers, fuente, marca.lineas, y, alfaTexto);
        }

        pose.popPose();
    }

    private static void fondo(PoseStack pose, MultiBufferSource buffers, Font fuente, Marca marca, float opacidad) {
        RenderType tipo = A_TRAVES_DE_PAREDES ? RenderType.textBackgroundSeeThrough() : RenderType.textBackground();
        VertexConsumer vc = buffers.getBuffer(tipo);

        Matrix4f m = pose.last().pose();

        int r = (COLOR_FONDO >> 16) & 0xFF;
        int g = (COLOR_FONDO >> 8) & 0xFF;
        int b = COLOR_FONDO & 0xFF;
        int a = Math.max(0, Math.min(255, Math.round(opacidad * 255.0F)));

        if (!FONDO_PEGADO) {
            cuadro(vc, m, marca.izq, marca.sup, marca.der, marca.inf, r, g, b, a);
            return;
        }

        int filas = 1 + marca.lineas.size();
        float arriba = marca.sup;
        float contenido = marca.sup + marca.margenY;

        for (int i = 0; i < filas; i++) {
            float izq;
            float der;
            float alto;
            float hueco;

            if (i == 0) {
                izq = -marca.anchoIcono / 2.0F + ICONO_OFFSET_X;
                der = izq + marca.anchoIcono;
                alto = marca.altoIcono;
                hueco = marca.hueco;
            } else {
                Linea linea = marca.lineas.get(i - 1);
                float escala = ESCALA_TEXTO * linea.escala();
                float ancho = fuente.width(linea.texto()) * escala;
                izq = -ancho / 2.0F + TEXTO_OFFSET_X;
                der = izq + ancho - escala;
                alto = altoLinea(fuente, escala);
                hueco = HUECO_ENTRE_LINEAS;
            }

            boolean ultima = i == filas - 1;
            float abajo = ultima ? contenido + alto + marca.margenY : contenido + alto + hueco / 2.0F;

            cuadro(vc, m, izq - FONDO_MARGEN_X, arriba, der + FONDO_MARGEN_X, abajo, r, g, b, a);

            arriba = abajo;
            contenido += alto + hueco;
        }
    }

    private static void cuadro(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1,
                               int r, int g, int b, int a) {
        float z = 0.01F;

        vc.vertex(m, x0, y0, z).color(r, g, b, a).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x0, y1, z).color(r, g, b, a).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x1, y1, z).color(r, g, b, a).uv2(LUZ_TOTAL).endVertex();
        vc.vertex(m, x1, y0, z).color(r, g, b, a).uv2(LUZ_TOTAL).endVertex();
    }

    private static float altoLinea(Font fuente, float escala) {
        return (fuente.lineHeight - 1) * escala;
    }

    private static double tamanioPorDistancia(double distancia) {
        if (DISTANCIA_TAMANIO_COMPLETO <= 0.0D || distancia <= DISTANCIA_TAMANIO_COMPLETO) return 1.0D;

        return Math.max(TAMANIO_LEJOS, DISTANCIA_TAMANIO_COMPLETO / distancia);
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

            y += altoLinea(fuente, escala) + HUECO_ENTRE_LINEAS;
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