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
import net.saullmc.pezntz.client.WaypointsCliente;
import net.saullmc.pezntz.waypoint.TiposWaypoint;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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

    public static final float ESCALA_TEXTO = 1F;

    public static final float ESCALA_NOMBRE = 1.0F;
    public static final float ESCALA_DISTANCIA = 1.2F;
    public static final float ESCALA_CONTADOR = 1.0F;

    public static final double SEPARACION_HITBOX = 0.3D;

    public static final boolean ICONO_SOBRE_EL_PUNTO = true;

    public static final boolean MOSTRAR_WAYPOINTS = true;

    public static final boolean VISIBLES_AL_ENTRAR = true;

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

    public static final boolean NUMERO_EN_NOMBRE = true;

    public static final float OPACIDAD_ENCIMADOS = 0.2F;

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

    private static boolean visibles = VISIBLES_AL_ENTRAR;

    public static boolean visibles() {
        return visibles;
    }

    public static void alternarVisibles() {
        visibles = !visibles;
    }

    private static final class Marca {
        String clave;
        ResourceLocation textura;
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

        float mirando;
        float atenuado = 1.0F;

        double izquierda() {
            return this.centroX + this.izq * this.tamanio;
        }

        double derecha() {
            return this.centroX + this.der * this.tamanio;
        }

        double arriba() {
            return this.centroY - this.sup * this.tamanio;
        }

        double abajo() {
            return this.centroY - this.inf * this.tamanio;
        }

        double iconoIzquierda() {
            return this.centroX + this.iconoIzq * this.tamanio;
        }

        double iconoDerecha() {
            return this.centroX + this.iconoDer * this.tamanio;
        }

        double iconoArriba() {
            return this.centroY - this.iconoSup * this.tamanio;
        }

        double iconoAbajo() {
            return this.centroY - this.iconoInf * this.tamanio;
        }
    }

    private static final Map<String, Float> ENFOQUE = new HashMap<>();

    private static long ultimoCuadro = 0L;

    @SubscribeEvent
    public static void alRenderizar(RenderLevelStageEvent evento) {
        if (evento.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (OCULTAR_CON_F1 && mc.options.hideGui) return;

        if (!visibles) return;

        Map<Integer, DropCliente.Dato> drops = DropCliente.activos();
        List<WaypointsCliente.Waypoint> waypoints = MOSTRAR_WAYPOINTS ? WaypointsCliente.aqui() : List.of();
        if (drops.isEmpty() && waypoints.isEmpty()) return;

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

        Set<String> claves = new HashSet<>();
        for (Integer id : drops.keySet()) claves.add(claveDrop(id));
        for (WaypointsCliente.Waypoint w : waypoints) claves.add(claveWaypoint(w));
        ENFOQUE.keySet().retainAll(claves);

        PoseStack vista = RenderSystem.getModelViewStack();
        vista.pushPose();
        vista.setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        boolean habiaProfundidad = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        if (A_TRAVES_DE_PAREDES) RenderSystem.disableDepthTest();

        List<Marca> marcas = new ArrayList<>();

        long tiempo = mc.level.getGameTime();

        for (Map.Entry<Integer, DropCliente.Dato> entrada : drops.entrySet()) {
            DropCliente.Dato dato = entrada.getValue();

            Vec3 ancla = DropCliente.techo(entrada.getKey(), dato, partialTick)
                    .add(0.0D, SEPARACION_HITBOX, 0.0D);

            String nombre = NUMERO_EN_NOMBRE && dato.numero() > 0 ? NOMBRE + " " + dato.numero() : NOMBRE;
            int ticks = (int) Math.max(0L, dato.tiempoApertura() - tiempo);

            Marca marca = preparar(mc, fuente, ojo, mira, arriba, izquierda, m11, altoGui, ancla,
                    claveDrop(entrada.getKey()), nombre, ticks, TEXTURA, TEXTURA_ANCHO, TEXTURA_ALTO);
            if (marca != null) marcas.add(marca);
        }

        for (WaypointsCliente.Waypoint w : waypoints) {
            Marca marca = preparar(mc, fuente, ojo, mira, arriba, izquierda, m11, altoGui, w.ancla(),
                    claveWaypoint(w), w.nombre(), w.ticksRestantes(tiempo),
                    w.tipo().textura(), w.tipo().texturaAncho(), w.tipo().texturaAlto());
            if (marca != null) marcas.add(marca);
        }

        double margenMira = MARGEN_MIRA / Math.max(1.0E-3D, m11 * altoGui / 2.0D);
        Marca enfocada = laQueMiras(marcas, margenMira);

        for (Marca marca : marcas) {
            marca.mirando = suavizar(marca.clave, marca == enfocada ? 1.0F : 0.0F, pasado);
        }

        atenuarEncimadas(marcas);

        marcas.sort((a, b) -> Double.compare(b.profundidad, a.profundidad));
        if (enfocada != null) {
            marcas.remove(enfocada);
            marcas.add(enfocada);
        }

        for (Marca marca : marcas) {
            dibujar(pose, buffers, fuente, camara, marca, marca.mirando);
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

    private static String claveDrop(int id) {
        return "d" + id;
    }

    private static String claveWaypoint(WaypointsCliente.Waypoint w) {
        return "w" + w.nombre().toLowerCase(Locale.ROOT);
    }

    @Nullable
    private static Marca preparar(Minecraft mc, Font fuente, Vec3 ojo, Vector3f mira, Vector3f arriba,
                                  Vector3f izquierda, float m11, int altoGui, Vec3 ancla, String clave,
                                  String nombre, int ticksContador, ResourceLocation textura,
                                  int texturaAncho, int texturaAlto) {

        Vec3 rel = ancla.subtract(ojo);
        double distancia = rel.length();
        if (distancia < 1.0E-3D) return null;

        double profundidad = rel.x * mira.x() + rel.y * mira.y() + rel.z * mira.z();
        if (profundidad <= 0.05D) return null;

        double factor = Math.min(distancia, DISTANCIA_DIBUJO) / distancia;

        Marca marca = new Marca();
        marca.clave = clave;
        marca.textura = textura;
        marca.profundidad = profundidad;
        marca.dibujo = rel.scale(factor);

        marca.pixel = TAMANIO_FIJO_EN_EL_MUNDO
                ? (float) (BLOQUES_POR_PIXEL * factor * ajusteDeTamanio(profundidad))
                : (float) (2.0D * profundidad * factor * TAMANIO_EN_PANTALLA * tamanioPorDistancia(distancia) / (m11 * altoGui));
        if (marca.pixel <= 0.0F) return null;

        List<Linea> lineas = new ArrayList<>();

        if (MOSTRAR_NOMBRE && nombre != null && !nombre.isEmpty()) {
            lineas.add(new Linea(nombre, COLOR_NOMBRE, ESCALA_NOMBRE));
        }

        if (MOSTRAR_DISTANCIA) {
            double metros = mc.player.position().distanceTo(ancla);
            lineas.add(new Linea(textoDistancia(metros), COLOR_DISTANCIA, ESCALA_DISTANCIA));
        }

        if (MOSTRAR_CONTADOR && ticksContador > 0) {
            lineas.add(new Linea(formatear(ticksContador), COLOR_CONTADOR, ESCALA_CONTADOR));
        }

        marca.lineas = lineas;
        marca.anchoIcono = texturaAncho * ESCALA_ICONO;
        marca.altoIcono = texturaAlto * ESCALA_ICONO;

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
        marca.sup = ICONO_SOBRE_EL_PUNTO ? -(marca.margenY + marca.altoIcono) : -marca.total;
        marca.inf = marca.sup + marca.total;

        marca.iconoIzq = -marca.anchoIcono / 2.0F + ICONO_OFFSET_X;
        marca.iconoDer = marca.iconoIzq + marca.anchoIcono;
        marca.iconoSup = marca.sup + marca.margenY + ICONO_OFFSET_Y;
        marca.iconoInf = marca.iconoSup + marca.altoIcono;

        double derechaRel = -(rel.x * izquierda.x() + rel.y * izquierda.y() + rel.z * izquierda.z());
        double altoRel = rel.x * arriba.x() + rel.y * arriba.y() + rel.z * arriba.z();

        marca.centroX = derechaRel / profundidad;
        marca.centroY = altoRel / profundidad;
        marca.tamanio = marca.pixel / (profundidad * factor);

        return marca;
    }

    private static void atenuarEncimadas(List<Marca> marcas) {
        if (marcas.size() < 2) return;

        for (Marca abierta : marcas) {
            float info = INFO_SOLO_AL_MIRAR ? abierta.mirando : 1.0F;
            if (info <= 0.0F) continue;

            for (Marca otra : marcas) {
                if (otra == abierta || otra.mirando >= abierta.mirando) continue;
                if (!tapa(abierta, otra)) continue;

                float atenuado = 1.0F - (1.0F - OPACIDAD_ENCIMADOS) * info;
                otra.atenuado = Math.min(otra.atenuado, atenuado);
            }
        }
    }

    private static boolean tapa(Marca abierta, Marca otra) {
        boolean infoOtra = !INFO_SOLO_AL_MIRAR || otra.mirando > 0.0F;

        double izq = infoOtra ? otra.izquierda() : otra.iconoIzquierda();
        double der = infoOtra ? otra.derecha() : otra.iconoDerecha();
        double arr = infoOtra ? otra.arriba() : otra.iconoArriba();
        double aba = infoOtra ? otra.abajo() : otra.iconoAbajo();

        return abierta.izquierda() < der && izq < abierta.derecha()
                && abierta.abajo() < arr && aba < abierta.arriba();
    }

    @Nullable
    private static Marca laQueMiras(List<Marca> marcas, double margen) {
        Marca mejor = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Marca m : marcas) {
            boolean abierta = !INFO_SOLO_AL_MIRAR || ENFOQUE.getOrDefault(m.clave, 0.0F) > 0.5F;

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

        float alfaIcono = (OPACIDAD_ICONO + (OPACIDAD_ICONO_MIRANDO - OPACIDAD_ICONO) * mirando) * marca.atenuado;
        float alfaTexto = (INFO_SOLO_AL_MIRAR
                ? OPACIDAD_TEXTO_MIRANDO * mirando
                : OPACIDAD_TEXTO + (OPACIDAD_TEXTO_MIRANDO - OPACIDAD_TEXTO) * mirando) * marca.atenuado;
        float alfaFondo = FONDO ? OPACIDAD_FONDO * info * marca.atenuado : 0.0F;

        pose.pushPose();
        pose.translate(marca.dibujo.x, marca.dibujo.y, marca.dibujo.z);
        pose.mulPose(camara.rotation());
        pose.scale(-marca.pixel, -marca.pixel, marca.pixel);

        if (alfaFondo > 0.004F) fondo(pose, buffers, fuente, marca, alfaFondo);

        float y = marca.sup + marca.margenY;
        icono(pose, buffers, marca.textura, marca.anchoIcono, marca.altoIcono, y, alfaIcono);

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

    public static String textoDistancia(double metros) {
        String texto = String.format(Locale.ROOT, "%." + Math.max(0, DECIMALES_DISTANCIA) + "f", metros);
        return texto + SUFIJO_DISTANCIA;
    }

    public static float altoLinea(Font fuente, float escala) {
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

    private static float suavizar(String id, float objetivo, float pasado) {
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

    private static void icono(PoseStack pose, MultiBufferSource buffers, ResourceLocation textura, float ancho,
                              float alto, float y, float opacidad) {
        RenderType tipo = A_TRAVES_DE_PAREDES ? RenderType.textSeeThrough(textura) : RenderType.text(textura);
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

    public static String formatear(int ticks) {
        return TiposWaypoint.formatear(ticks);
    }
}