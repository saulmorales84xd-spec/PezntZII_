package net.saullmc.pezntz.client.map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.client.DropCliente;
import net.saullmc.pezntz.client.KeyBindingHandler;
import net.saullmc.pezntz.client.WaypointsCliente;
import net.saullmc.pezntz.client.hud.DropWaypointOverlay;
import net.saullmc.pezntz.waypoint.TipoWaypoint;
import net.saullmc.pezntz.mapa.DatosMapa;
import net.saullmc.pezntz.mapa.MapaInfo;
import net.saullmc.pezntz.mapa.MarcadorMapa;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapaScreen extends Screen {

    public static final float TAMANIO_PANEL = 0.92F;

    public static final int PANEL_OFFSET_X = 0;
    public static final int PANEL_OFFSET_Y = 0;

    public static final int COLOR_FONDO = 0xF2101010;

    public static final int COLOR_BORDE = 0xFF000000;
    public static final int GROSOR_BORDE = 2;

    public static final float ZOOM_MAXIMO = 16.0F;

    public static final float ZOOM_PASO = 1.25F;

    public static final int BOTON_ARRASTRAR = 1;

    public static final boolean RECORDAR_VISTA = false;

    public static final boolean SUAVIZAR = true;

    public static final boolean PIXELADO_AL_ACERCAR = true;

    public static final boolean MOSTRAR_TEXTURAS = true;

    public static final float ZOOM_TEXTURAS = 6.0F;

    public static final String TEXTO_SIN_MAPA = "No hay mapa";
    public static final String TEXTO_CARGANDO = "Cargando mapa";
    public static final String TEXTO_PREPARANDO = "Preparando mapa";
    public static final int COLOR_TEXTO_AVISO = 0xFFAAAAAA;

    public static final ResourceLocation ICONO_DROP =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/item/marcador_drop.png");
    public static final int ICONO_DROP_ANCHO = 16;
    public static final int ICONO_DROP_ALTO = 16;

    public static final String NOMBRE_DROP = "Airdrop";

    public static final boolean MOSTRAR_DROPS = true;
    public static final boolean MOSTRAR_MARCADORES = true;
    public static final boolean MOSTRAR_WAYPOINTS = true;

    public static final float ICONO_TAMANIO = 16.0F;

    public static final float ESCALA_DROPS = 1.0F;
    public static final float ESCALA_MARCADORES = 1.0F;
    public static final float ESCALA_WAYPOINTS = 1.0F;

    public static final float ICONO_CRECER_CON_ZOOM = 0.0F;

    public static final float ICONO_MINIMO = 6.0F;
    public static final float ICONO_MAXIMO = 64.0F;

    public static final boolean MOSTRAR_ETIQUETAS = true;

    public static final boolean ETIQUETAS_SOLO_AL_PASAR_RATON = false;

    public static final boolean ETIQUETA_NOMBRE = true;
    public static final boolean ETIQUETA_DISTANCIA = true;
    public static final boolean ETIQUETA_CONTADOR = false;

    public static final float ESCALA_ETIQUETA = 1.0F;

    public static final float OPACIDAD_ETIQUETAS_TAPADAS = 0.2F;

    public static final boolean MOSTRAR_JUGADOR = true;

    public static final int COLOR_FLECHA = 0xFFFF0000;

    public static final float TAMANIO_FLECHA = 9.0F;

    public static final float ANCHO_FLECHA = 0.8F;

    public static final boolean CONTORNO_FLECHA = false;
    public static final int COLOR_CONTORNO_FLECHA = 0xFF000000;
    public static final float GROSOR_CONTORNO_FLECHA = 1.0F;

    private static String vistaId = null;
    private static double vistaX;
    private static double vistaZ;
    private static double vistaZoom;

    private static final float Z_FONDOS = 20.0F;
    private static final float Z_ICONOS = 50.0F;
    private static final float Z_TEXTOS = 250.0F;
    private static final float Z_ENCIMA = 260.0F;

    private interface Icono {
        void dibujar(GuiGraphics g, float z, float opacidad);
    }

    private record Linea(String texto, int color, float escala) {
    }

    private record Fila(float izq, float der, float arriba, float abajo) {
    }

    private record Texto(String texto, int color, float escala, float x, float y) {
    }

    private static final class Punto {
        String nombre;
        float x;
        float y;
        float ancho;
        float alto;
        Icono icono;

        final List<Fila> filas = new ArrayList<>();
        final List<Texto> textos = new ArrayList<>();

        float izq;
        float der;
        float arriba;
        float abajo;

        boolean tocaIcono(double mx, double my) {
            return mx >= this.x - this.ancho / 2.0F && mx <= this.x + this.ancho / 2.0F
                    && my >= this.y - this.alto / 2.0F && my <= this.y + this.alto / 2.0F;
        }

        boolean tocaEtiqueta(double mx, double my) {
            return mx >= this.izq && mx <= this.der && my >= this.arriba && my <= this.abajo;
        }

        boolean seEncimaCon(Punto otro, boolean soloIcono) {
            float izq = soloIcono ? this.x - this.ancho / 2.0F : this.izq;
            float der = soloIcono ? this.x + this.ancho / 2.0F : this.der;
            float arriba = soloIcono ? this.y - this.alto / 2.0F : this.arriba;
            float abajo = soloIcono ? this.y + this.alto / 2.0F : this.abajo;

            return izq < otro.der && otro.izq < der && arriba < otro.abajo && otro.arriba < abajo;
        }
    }

    private final Map<String, ItemStack> iconos = new HashMap<>();

    private int panelX;
    private int panelY;
    private int panelLado;

    private String idActual = null;

    private double centroX;
    private double centroZ;
    private double zoom = 1.0D;

    private boolean arrastrando = false;

    public MapaScreen() {
        super(Component.empty());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        this.panelLado = Math.max(16, Math.round(Math.min(this.width, this.height) * TAMANIO_PANEL));
        this.panelX = (this.width - this.panelLado) / 2 + PANEL_OFFSET_X;
        this.panelY = (this.height - this.panelLado) / 2 + PANEL_OFFSET_Y;
        this.idActual = null;
    }

    private double zoomMinimo(DatosMapa d) {
        return this.panelLado / (double) Math.max(1, d.bloquesLado());
    }

    private double zoomMaximo(DatosMapa d) {
        return Math.max(zoomMinimo(d), ZOOM_MAXIMO);
    }

    private void prepararVista(DatosMapa d) {
        this.idActual = d.id;

        if (RECORDAR_VISTA && d.id.equals(vistaId)) {
            this.centroX = vistaX;
            this.centroZ = vistaZ;
            this.zoom = vistaZoom;
        } else {
            this.centroX = d.x0 + d.bloquesLado() / 2.0D;
            this.centroZ = d.z0 + d.bloquesLado() / 2.0D;
            this.zoom = zoomMinimo(d);
        }

        limitar(d);
    }

    private void limitar(DatosMapa d) {
        this.zoom = Math.max(zoomMinimo(d), Math.min(zoomMaximo(d), this.zoom));

        double mitad = this.panelLado / 2.0D / this.zoom;
        double lado = d.bloquesLado();

        this.centroX = sujetar(this.centroX, d.x0 + mitad, d.x0 + lado - mitad, d.x0 + lado / 2.0D);
        this.centroZ = sujetar(this.centroZ, d.z0 + mitad, d.z0 + lado - mitad, d.z0 + lado / 2.0D);
    }

    private static double sujetar(double valor, double minimo, double maximo, double centro) {
        if (minimo > maximo) return centro;
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private void guardarVista() {
        if (!RECORDAR_VISTA || this.idActual == null) return;

        vistaId = this.idActual;
        vistaX = this.centroX;
        vistaZ = this.centroZ;
        vistaZoom = this.zoom;
    }

    private float pantallaX(double mundoX) {
        return (float) (this.panelX + this.panelLado / 2.0D + (mundoX - this.centroX) * this.zoom);
    }

    private float pantallaY(double mundoZ) {
        return (float) (this.panelY + this.panelLado / 2.0D + (mundoZ - this.centroZ) * this.zoom);
    }

    private boolean dentroPanel(double x, double y) {
        return x >= this.panelX && x < this.panelX + this.panelLado
                && y >= this.panelY && y < this.panelY + this.panelLado;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, COLOR_FONDO);

        if (GROSOR_BORDE > 0 && (COLOR_BORDE >>> 24) != 0) {
            int b = GROSOR_BORDE;
            g.fill(this.panelX - b, this.panelY - b, this.panelX + this.panelLado + b, this.panelY, COLOR_BORDE);
            g.fill(this.panelX - b, this.panelY + this.panelLado, this.panelX + this.panelLado + b, this.panelY + this.panelLado + b, COLOR_BORDE);
            g.fill(this.panelX - b, this.panelY, this.panelX, this.panelY + this.panelLado, COLOR_BORDE);
            g.fill(this.panelX + this.panelLado, this.panelY, this.panelX + this.panelLado + b, this.panelY + this.panelLado, COLOR_BORDE);
        }

        MapaInfo info = MapaCliente.info();
        DatosMapa d = MapaCliente.datos();

        if (info == null || !MapaCliente.hayMapa()) {
            aviso(g, TEXTO_SIN_MAPA);
            return;
        }

        if (MapaCliente.descargando()) {
            aviso(g, TEXTO_CARGANDO.isEmpty() ? "" : TEXTO_CARGANDO + " " + Math.round(MapaCliente.progreso() * 100.0F) + "%");
            return;
        }

        if (!MapaCliente.listo() || d == null) {
            aviso(g, TEXTO_PREPARANDO);
            return;
        }

        if (!d.id.equals(this.idActual)) prepararVista(d);

        g.enableScissor(this.panelX, this.panelY, this.panelX + this.panelLado, this.panelY + this.panelLado);

        dibujarImagen(g, d);

        if (MOSTRAR_TEXTURAS && this.zoom >= ZOOM_TEXTURAS) dibujarTexturas(g, d);

        String encima = dibujarMarcadores(g, d, mouseX, mouseY, partialTick);

        if (MOSTRAR_JUGADOR) dibujarJugador(g, d, partialTick);

        g.disableScissor();

        if (encima != null && !encima.isEmpty()) {
            g.renderTooltip(this.font, Component.literal(encima), mouseX, mouseY);
        }
    }

    private void aviso(GuiGraphics g, String texto) {
        if (texto == null || texto.isEmpty()) return;

        int ancho = this.font.width(texto);
        g.drawString(this.font, texto, (this.width - ancho) / 2, (this.height - this.font.lineHeight) / 2,
                COLOR_TEXTO_AVISO, false);
    }

    private void dibujarImagen(GuiGraphics g, DatosMapa d) {
        float x0 = pantallaX(d.x0);
        float y0 = pantallaY(d.z0);
        float x1 = pantallaX(d.x0 + d.bloquesLado());
        float y1 = pantallaY(d.z0 + d.bloquesLado());

        TexturaMapa tex = MapaCliente.texturaMapa();
        if (tex == null) return;

        tex.filtro(SUAVIZAR, PIXELADO_AL_ACERCAR);

        ResourceLocation textura = MapaCliente.textura();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, textura);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        Matrix4f m = g.pose().last().pose();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();

        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bb.vertex(m, x0, y0, 0.0F).uv(0.0F, 0.0F).endVertex();
        bb.vertex(m, x0, y1, 0.0F).uv(0.0F, 1.0F).endVertex();
        bb.vertex(m, x1, y1, 0.0F).uv(1.0F, 1.0F).endVertex();
        bb.vertex(m, x1, y0, 0.0F).uv(1.0F, 0.0F).endVertex();
        BufferUploader.drawWithShader(bb.end());
    }

    private void dibujarTexturas(GuiGraphics g, DatosMapa d) {
        double mitad = this.panelLado / 2.0D / this.zoom;
        int bpp = d.bpp;

        int iDesde = Math.max(0, (int) Math.floor((this.centroX - mitad - d.x0) / bpp));
        int iHasta = Math.min(d.lado - 1, (int) Math.floor((this.centroX + mitad - d.x0) / bpp));
        int jDesde = Math.max(0, (int) Math.floor((this.centroZ - mitad - d.z0) / bpp));
        int jHasta = Math.min(d.lado - 1, (int) Math.floor((this.centroZ + mitad - d.z0) / bpp));

        if (iDesde > iHasta || jDesde > jHasta) return;

        ColoresMapa colores = MapaCliente.colores();

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f m = g.pose().last().pose();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        for (int j = jDesde; j <= jHasta; j++) {
            for (int i = iDesde; i <= iHasta; i++) {
                int c = j * d.lado + i;
                int e = d.estado[c];
                if (e < 0) continue;

                TextureAtlasSprite sprite = colores.sprite(d, e);
                if (sprite == null) continue;

                int tinte = colores.tinte(d, e, d.bioma[c]);
                float brillo = ColoresMapa.brillo(d, i, j);

                int rojo = Math.min(255, Math.round(((tinte >> 16) & 255) * brillo));
                int verde = Math.min(255, Math.round(((tinte >> 8) & 255) * brillo));
                int azul = Math.min(255, Math.round((tinte & 255) * brillo));

                float u0 = sprite.getU0();
                float u1 = sprite.getU1();
                float v0 = sprite.getV0();
                float v1 = sprite.getV1();

                for (int a = 0; a < bpp; a++) {
                    for (int b = 0; b < bpp; b++) {
                        double mundoX = d.x0 + (double) i * bpp + a;
                        double mundoZ = d.z0 + (double) j * bpp + b;

                        float sx0 = pantallaX(mundoX);
                        float sx1 = pantallaX(mundoX + 1.0D);
                        float sy0 = pantallaY(mundoZ);
                        float sy1 = pantallaY(mundoZ + 1.0D);

                        bb.vertex(m, sx0, sy0, 0.0F).uv(u0, v0).color(rojo, verde, azul, 255).endVertex();
                        bb.vertex(m, sx0, sy1, 0.0F).uv(u0, v1).color(rojo, verde, azul, 255).endVertex();
                        bb.vertex(m, sx1, sy1, 0.0F).uv(u1, v1).color(rojo, verde, azul, 255).endVertex();
                        bb.vertex(m, sx1, sy0, 0.0F).uv(u1, v0).color(rojo, verde, azul, 255).endVertex();
                    }
                }
            }
        }

        BufferUploader.drawWithShader(bb.end());
        RenderSystem.disableBlend();
    }

    @Nullable
    private String dibujarMarcadores(GuiGraphics g, DatosMapa d, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        if (!mc.level.dimension().location().toString().equals(d.dimension)) return null;

        float factor = (float) Math.pow(this.zoom / zoomMinimo(d), ICONO_CRECER_CON_ZOOM);
        Vec3 jugador = mc.player == null ? null : mc.player.position();

        List<Punto> puntos = new ArrayList<>();

        if (MOSTRAR_MARCADORES) {
            for (MarcadoresMapa.Marcador m : MarcadoresMapa.FIJOS) {
                float tamanio = tamanio(factor * ESCALA_MARCADORES * m.escala());
                float alto = tamanio * m.texturaAlto() / (float) Math.max(1, m.texturaAncho());
                double mx = m.x() + 0.5D;
                double mz = m.z() + 0.5D;

                agregar(puntos, mx, mz, tamanio, alto, m.nombre(), m.colorNombre(), distanciaPlana(jugador, mx, mz), 0,
                        (gg, z, opacidad) -> textura(gg, mx, mz, m.textura(), m.texturaAncho(), m.texturaAlto(),
                                tamanio, z, opacidad));
            }

            for (MarcadorMapa m : MapaCliente.marcadores()) {
                float tamanio = tamanio(factor * ESCALA_MARCADORES);
                double mx = m.x() + 0.5D;
                double mz = m.z() + 0.5D;

                Icono icono;
                if (m.icono().endsWith(".png")) {
                    ResourceLocation tex = ResourceLocation.tryParse(m.icono());
                    if (tex == null) continue;
                    icono = (gg, z, opacidad) -> textura(gg, mx, mz, tex, 16, 16, tamanio, z, opacidad);
                } else {
                    ItemStack stack = icono(m.icono());
                    if (stack.isEmpty()) continue;
                    icono = (gg, z, opacidad) -> item(gg, mx, mz, stack, tamanio, z);
                }

                agregar(puntos, mx, mz, tamanio, tamanio, m.nombre(), DropWaypointOverlay.COLOR_NOMBRE,
                        distanciaPlana(jugador, mx, mz), 0, icono);
            }
        }

        if (MOSTRAR_DROPS) {
            float tamanio = tamanio(factor * ESCALA_DROPS);
            float alto = tamanio * ICONO_DROP_ALTO / (float) Math.max(1, ICONO_DROP_ANCHO);

            for (Map.Entry<Integer, DropCliente.Dato> entrada : DropCliente.activos().entrySet()) {
                Vec3 pos = DropCliente.techo(entrada.getKey(), entrada.getValue(), partialTick);

                int numero = entrada.getValue().numero();
                String nombre = DropWaypointOverlay.NUMERO_EN_NOMBRE && numero > 0 ? NOMBRE_DROP + " " + numero : NOMBRE_DROP;

                double metros = jugador == null ? -1.0D
                        : jugador.distanceTo(pos.add(0.0D, DropWaypointOverlay.SEPARACION_HITBOX, 0.0D));

                int ticks = (int) Math.max(0L, entrada.getValue().tiempoApertura() - mc.level.getGameTime());

                agregar(puntos, pos.x, pos.z, tamanio, alto, nombre, DropWaypointOverlay.COLOR_NOMBRE, metros, ticks,
                        (gg, z, opacidad) -> textura(gg, pos.x, pos.z, ICONO_DROP, ICONO_DROP_ANCHO, ICONO_DROP_ALTO,
                                tamanio, z, opacidad));
            }
        }

        if (MOSTRAR_WAYPOINTS) {
            for (WaypointsCliente.Waypoint w : WaypointsCliente.enDimension(d.dimension)) {
                TipoWaypoint tipo = w.tipo();
                float tamanio = tamanio(factor * ESCALA_WAYPOINTS);
                float alto = tamanio * tipo.texturaAlto() / (float) Math.max(1, tipo.texturaAncho());

                Vec3 ancla = w.ancla();
                double metros = jugador == null ? -1.0D : jugador.distanceTo(ancla);

                agregar(puntos, ancla.x, ancla.z, tamanio, alto, w.nombre(), DropWaypointOverlay.COLOR_NOMBRE, metros,
                        w.ticksRestantes(mc.level.getGameTime()),
                        (gg, z, opacidad) -> textura(gg, ancla.x, ancla.z, tipo.textura(), tipo.texturaAncho(),
                                tipo.texturaAlto(), tamanio, z, opacidad));
            }
        }

        if (puntos.isEmpty()) return null;

        Punto encima = dentroPanel(mouseX, mouseY) ? bajoElRaton(puntos, mouseX, mouseY) : null;

        if (!MOSTRAR_ETIQUETAS) {
            for (Punto p : puntos) p.icono.dibujar(g, Z_ICONOS, 1.0F);
            return encima == null ? null : encima.nombre;
        }

        boolean todas = !ETIQUETAS_SOLO_AL_PASAR_RATON;

        if (todas) {
            for (Punto p : puntos) {
                if (p != encima) fondo(g, p, opacidad(p, encima), Z_FONDOS);
            }
        }

        for (Punto p : puntos) {
            if (p != encima) p.icono.dibujar(g, Z_ICONOS, opacidad(p, encima));
        }

        if (todas) {
            for (Punto p : puntos) {
                if (p != encima) textos(g, p, opacidad(p, encima), Z_TEXTOS);
            }
        }

        if (encima != null) {
            fondo(g, encima, 1.0F, Z_ENCIMA);
            encima.icono.dibujar(g, Z_ENCIMA + 10.0F, 1.0F);
            textos(g, encima, 1.0F, Z_ENCIMA + 30.0F);
        }

        return null;
    }

    private void agregar(List<Punto> puntos, double mundoX, double mundoZ, float ancho, float alto, String nombre,
                         int colorNombre, double metros, int ticksContador, Icono icono) {

        float x = pantallaX(mundoX);
        float y = pantallaY(mundoZ);
        if (!visible(x, y, Math.max(ancho, alto))) return;

        Punto p = new Punto();
        p.nombre = nombre;
        p.x = x;
        p.y = y;
        p.ancho = ancho;
        p.alto = alto;
        p.icono = icono;

        List<Linea> lineas = new ArrayList<>();
        if (ETIQUETA_NOMBRE && nombre != null && !nombre.isEmpty()) {
            lineas.add(new Linea(nombre, colorNombre, DropWaypointOverlay.ESCALA_NOMBRE));
        }
        if (ETIQUETA_DISTANCIA && metros >= 0.0D) {
            lineas.add(new Linea(DropWaypointOverlay.textoDistancia(metros), DropWaypointOverlay.COLOR_DISTANCIA,
                    DropWaypointOverlay.ESCALA_DISTANCIA));
        }
        if (ETIQUETA_CONTADOR && ticksContador > 0) {
            lineas.add(new Linea(DropWaypointOverlay.formatear(ticksContador), DropWaypointOverlay.COLOR_CONTADOR,
                    DropWaypointOverlay.ESCALA_CONTADOR));
        }

        medir(p, lineas);
        puntos.add(p);
    }

    private void medir(Punto p, List<Linea> lineas) {
        float s = ESCALA_ETIQUETA;
        boolean conFondo = DropWaypointOverlay.FONDO;

        float margenX = conFondo ? DropWaypointOverlay.FONDO_MARGEN_X * s : 0.0F;
        float margenY = conFondo ? DropWaypointOverlay.FONDO_MARGEN_Y * s : 0.0F;
        float huecoIcono = lineas.isEmpty() ? 0.0F : DropWaypointOverlay.HUECO_TRAS_MARCA * s;
        float huecoLineas = DropWaypointOverlay.HUECO_ENTRE_LINEAS * s;

        float contenido = p.y - p.alto / 2.0F;
        float arriba = contenido - margenY;

        p.izq = p.x - p.ancho / 2.0F - margenX;
        p.der = p.x + p.ancho / 2.0F + margenX;
        p.arriba = arriba;

        int filas = 1 + lineas.size();
        for (int i = 0; i < filas; i++) {
            float izq;
            float der;
            float alto;
            float hueco;

            if (i == 0) {
                izq = p.x - p.ancho / 2.0F;
                der = p.x + p.ancho / 2.0F;
                alto = p.alto;
                hueco = huecoIcono;
            } else {
                Linea linea = lineas.get(i - 1);
                float escala = DropWaypointOverlay.ESCALA_TEXTO * linea.escala() * s;
                float ancho = this.font.width(linea.texto()) * escala;

                izq = p.x - ancho / 2.0F;
                der = izq + ancho - escala;
                alto = DropWaypointOverlay.altoLinea(this.font, escala);
                hueco = huecoLineas;

                p.textos.add(new Texto(linea.texto(), linea.color(), escala, izq, contenido));
            }

            boolean ultima = i == filas - 1;
            float abajo = ultima ? contenido + alto + margenY : contenido + alto + hueco / 2.0F;

            p.filas.add(new Fila(izq - margenX, der + margenX, arriba, abajo));
            p.izq = Math.min(p.izq, izq - margenX);
            p.der = Math.max(p.der, der + margenX);

            arriba = abajo;
            contenido += alto + hueco;
        }

        p.abajo = arriba;
    }

    @Nullable
    private Punto bajoElRaton(List<Punto> puntos, int mouseX, int mouseY) {
        Punto mejor = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Punto p : puntos) {
            if (!p.tocaIcono(mouseX, mouseY)) continue;

            double dx = mouseX - p.x;
            double dy = mouseY - p.y;
            double distancia = dx * dx + dy * dy;

            if (distancia <= mejorDistancia) {
                mejorDistancia = distancia;
                mejor = p;
            }
        }

        if (mejor != null || !MOSTRAR_ETIQUETAS || ETIQUETAS_SOLO_AL_PASAR_RATON) return mejor;

        for (Punto p : puntos) {
            if (p.tocaEtiqueta(mouseX, mouseY)) mejor = p;
        }

        return mejor;
    }

    private static float opacidad(Punto p, @Nullable Punto encima) {
        if (encima == null || p == encima) return 1.0F;
        return p.seEncimaCon(encima, ETIQUETAS_SOLO_AL_PASAR_RATON) ? OPACIDAD_ETIQUETAS_TAPADAS : 1.0F;
    }

    private void fondo(GuiGraphics g, Punto p, float opacidad, float z) {
        if (!DropWaypointOverlay.FONDO) return;

        float alfa = DropWaypointOverlay.OPACIDAD_FONDO * opacidad;
        if (alfa <= 0.004F) return;

        int a = Math.max(0, Math.min(255, Math.round(alfa * 255.0F)));
        int color = (a << 24) | (DropWaypointOverlay.COLOR_FONDO & 0xFFFFFF);

        if (!DropWaypointOverlay.FONDO_PEGADO) {
            rect(g, p.izq, p.arriba, p.der, p.abajo, z, color);
            return;
        }

        for (Fila fila : p.filas) {
            rect(g, fila.izq(), fila.arriba(), fila.der(), fila.abajo(), z, color);
        }
    }

    private void textos(GuiGraphics g, Punto p, float opacidad, float z) {
        int a = Math.max(26, Math.min(255, Math.round(opacidad * 255.0F)));

        for (Texto texto : p.textos) {
            g.pose().pushPose();
            g.pose().translate(texto.x(), texto.y(), z);
            g.pose().scale(texto.escala(), texto.escala(), 1.0F);
            g.drawString(this.font, texto.texto(), 0, 0, (a << 24) | (texto.color() & 0xFFFFFF),
                    DropWaypointOverlay.SOMBRA_TEXTO);
            g.pose().popPose();
        }
    }

    private static void rect(GuiGraphics g, float x0, float y0, float x1, float y1, float z, int color) {
        final float precision = 16.0F;

        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, z);
        g.pose().scale(1.0F / precision, 1.0F / precision, 1.0F);
        g.fill(Math.round(x0 * precision), Math.round(y0 * precision),
                Math.round(x1 * precision), Math.round(y1 * precision), color);
        g.pose().popPose();
    }

    private static double distanciaPlana(@Nullable Vec3 jugador, double x, double z) {
        if (jugador == null) return -1.0D;

        double dx = jugador.x - x;
        double dz = jugador.z - z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void dibujarJugador(GuiGraphics g, DatosMapa d, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!mc.level.dimension().location().toString().equals(d.dimension)) return;

        Vec3 pos = mc.player.getPosition(partialTick);
        float x = pantallaX(pos.x);
        float y = pantallaY(pos.z);
        if (!visible(x, y, TAMANIO_FLECHA)) return;

        float angulo = mc.player.getViewYRot(partialTick) + 180.0F;

        g.pose().pushPose();
        g.pose().translate(x, y, 300.0F);
        g.pose().mulPose(Axis.ZP.rotationDegrees(angulo));

        if (CONTORNO_FLECHA) flecha(g, TAMANIO_FLECHA + GROSOR_CONTORNO_FLECHA * 2.0F, COLOR_CONTORNO_FLECHA);
        flecha(g, TAMANIO_FLECHA, COLOR_FLECHA);

        g.pose().popPose();
    }

    private static void flecha(GuiGraphics g, float largo, int color) {
        float mitad = largo / 2.0F;
        float ancho = largo * ANCHO_FLECHA / 2.0F;

        float puntaY = -mitad;
        float coladaY = mitad * 0.8F;
        float muescaY = mitad * 0.3F;

        int a = (color >>> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int v = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Matrix4f m = g.pose().last().pose();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        bb.vertex(m, 0.0F, puntaY, 0.0F).color(r, v, b, a).endVertex();
        bb.vertex(m, -ancho, coladaY, 0.0F).color(r, v, b, a).endVertex();
        bb.vertex(m, 0.0F, muescaY, 0.0F).color(r, v, b, a).endVertex();

        bb.vertex(m, 0.0F, puntaY, 0.0F).color(r, v, b, a).endVertex();
        bb.vertex(m, 0.0F, muescaY, 0.0F).color(r, v, b, a).endVertex();
        bb.vertex(m, ancho, coladaY, 0.0F).color(r, v, b, a).endVertex();

        BufferUploader.drawWithShader(bb.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static float tamanio(float factor) {
        return Math.max(ICONO_MINIMO, Math.min(ICONO_MAXIMO, ICONO_TAMANIO * factor));
    }

    private boolean visible(float x, float y, float tamanio) {
        float margen = tamanio;
        return x >= this.panelX - margen && x <= this.panelX + this.panelLado + margen
                && y >= this.panelY - margen && y <= this.panelY + this.panelLado + margen;
    }

    private void textura(GuiGraphics g, double mundoX, double mundoZ, ResourceLocation textura,
                         int texturaAncho, int texturaAlto, float tamanio, float z, float opacidad) {

        float x = pantallaX(mundoX);
        float y = pantallaY(mundoZ);

        float ancho = tamanio;
        float alto = tamanio * texturaAlto / (float) Math.max(1, texturaAncho);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacidad);

        g.pose().pushPose();
        g.pose().translate(x - ancho / 2.0F, y - alto / 2.0F, z);
        g.pose().scale(ancho / texturaAncho, alto / texturaAlto, 1.0F);
        g.blit(textura, 0, 0, 0.0F, 0.0F, texturaAncho, texturaAlto, texturaAncho, texturaAlto);
        g.pose().popPose();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private void item(GuiGraphics g, double mundoX, double mundoZ, ItemStack stack, float tamanio, float z) {
        if (stack.isEmpty()) return;

        float x = pantallaX(mundoX);
        float y = pantallaY(mundoZ);

        float escala = tamanio / 16.0F;

        g.pose().pushPose();
        g.pose().translate(x - tamanio / 2.0F, y - tamanio / 2.0F, z - 150.0F * escala);
        g.pose().scale(escala, escala, escala);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    private ItemStack icono(String id) {
        return this.iconos.computeIfAbsent(id, clave -> {
            ResourceLocation rl = ResourceLocation.tryParse(clave);
            if (rl == null) return ItemStack.EMPTY;

            Item item = BuiltInRegistries.ITEM.get(rl);
            return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
        });
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int boton) {
        if (boton == BOTON_ARRASTRAR && dentroPanel(mouseX, mouseY)) {
            this.arrastrando = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, boton);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int boton) {
        if (boton == BOTON_ARRASTRAR) this.arrastrando = false;
        return super.mouseReleased(mouseX, mouseY, boton);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int boton, double dx, double dy) {
        DatosMapa d = MapaCliente.datos();

        if (boton != BOTON_ARRASTRAR || !this.arrastrando || d == null || !MapaCliente.listo()) {
            return super.mouseDragged(mouseX, mouseY, boton, dx, dy);
        }

        this.centroX -= dx / this.zoom;
        this.centroZ -= dy / this.zoom;

        limitar(d);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        DatosMapa d = MapaCliente.datos();
        if (d == null || !MapaCliente.listo() || delta == 0.0D) return false;
        if (!dentroPanel(mouseX, mouseY)) return false;

        double centroPanelX = this.panelX + this.panelLado / 2.0D;
        double centroPanelY = this.panelY + this.panelLado / 2.0D;

        double antesX = this.centroX + (mouseX - centroPanelX) / this.zoom;
        double antesZ = this.centroZ + (mouseY - centroPanelY) / this.zoom;

        this.zoom = Math.max(zoomMinimo(d), Math.min(zoomMaximo(d), this.zoom * Math.pow(ZOOM_PASO, delta)));

        this.centroX = antesX - (mouseX - centroPanelX) / this.zoom;
        this.centroZ = antesZ - (mouseY - centroPanelY) / this.zoom;

        limitar(d);
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int codigo, int modificadores) {
        if (KeyBindingHandler.MAPA_KEY.matches(tecla, codigo)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(tecla, codigo, modificadores);
    }

    @Override
    public void removed() {
        guardarVista();
        super.removed();
    }

    @Override
    public void resize(Minecraft mc, int ancho, int alto) {
        guardarVista();
        super.resize(mc, ancho, alto);
    }
}