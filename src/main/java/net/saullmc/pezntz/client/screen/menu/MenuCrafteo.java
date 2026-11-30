package net.saullmc.pezntz.client.screen.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.client.tooltip.ItemEnImagen;
import net.saullmc.pezntz.item.ModTooltips;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.ForgeHooks;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MenuCrafteo {

    public static final boolean MENUS_AUTOMATICOS = true;

    public static final ResourceLocation TEXTURA =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/gui/menu_crafteo.png");

    public static final int TEXTURA_ANCHO = 48;
    public static final int TEXTURA_ALTO = 38;

    public static final boolean MOSTRAR_NOMBRE = true;

    public static final float NOMBRE_X = 24.0F;
    public static final float NOMBRE_Y = 9.5F;

    public static final float NOMBRE_ANCHO_MAXIMO = 38.0F;
    public static final float NOMBRE_ALTO_MAXIMO = 7.0F;

    public static final float NOMBRE_ESCALA = 0.3F;

    public static final boolean NOMBRE_DOS_LINEAS = true;

    public static final int NOMBRE_HUECO_LINEAS = 1;

    public static final boolean NOMBRE_SOMBRA = false;

    public static final boolean MOSTRAR_ITEM_PRINCIPAL = true;

    public static final float ITEM_PRINCIPAL_X = 6.0F;
    public static final float ITEM_PRINCIPAL_Y = 20.0F;

    public static final float ITEM_PRINCIPAL_TAMANIO = 8.0F;

    public static final boolean RECETA_AUTOMATICA = true;

    public static final float RECETA_X = 29.0F;
    public static final float RECETA_Y = 17.0F;

    public static final float RECETA_PASO = 5.0F;

    public static final float ITEMS_TAMANIO = 4.0F;

    public static final float ESCALA_ITEMS = 1.0F;

    public static final float ITEMS_OFFSET_X = 1F;
    public static final float ITEMS_OFFSET_Y = 0.0F;

    public static final boolean ITEMS_CANTIDAD = true;

    public static final float TEXTO_ESCALA = 0.25F;

    public static final boolean TEXTO_SOMBRA = false;

    public static final int COLOR_ITEM_SOBRE = 0xFFFFFF;

    /**
     * Renders que usan el fondo de horno (menu_horno.png) en vez del de crafteo.
     * Tambien puedes ponerle .menuHorno() a cualquier render en MenuSeccionScreen.
     */
    public static final String[] ITEMS_HORNO = {
            "pezntz:peznsinita_ingot",
            "pezntz:placa_acero",
            "pezntz:titanium_ingot"
    };

    public static final ResourceLocation TEXTURA_HORNO =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/gui/menu_horno.png");

    public static final int HORNO_ANCHO = 48;
    public static final int HORNO_ALTO = 38;

    /** Centro de la barra del nombre en menu_horno.png. */
    public static final float HORNO_NOMBRE_X = NOMBRE_X;
    public static final float HORNO_NOMBRE_Y = NOMBRE_Y;

    /** Donde va el material (lo que se funde) en menu_horno.png: del lado izquierdo. */
    public static final float HORNO_MATERIAL_X = 6.0F;
    public static final float HORNO_MATERIAL_Y = 20.0F;
    public static final float HORNO_MATERIAL_TAMANIO = 8.0F;

    /** Donde va el resultado (el item del boton) en menu_horno.png: del lado derecho. */
    public static final float HORNO_RESULTADO_X = 32.0F;
    public static final float HORNO_RESULTADO_Y = 20.0F;
    public static final float HORNO_RESULTADO_TAMANIO = 8.0F;

    /** true = el carbon u otro combustible de la receta no sale; el material es el primer item que no se quema. */
    public static final boolean HORNO_SALTAR_COMBUSTIBLE = true;

    private static final float RECETA_ORIGEN = 0.7F;
    private static final float RECETA_PASO_ORIGINAL = 5.0F;

    private static final java.util.Set<String> SET_HORNO = java.util.Set.of(ITEMS_HORNO);

    public record ItemEnMenu(ItemStack stack, float x, float y, float escala) {
    }

    public record TextoEnMenu(String texto, float x, float y, float escala) {
    }

    /** El item que tiene el mouse encima y donde quedo dibujado en pantalla (x, y y lado del cuadro). */
    public record Encima(ItemStack stack, boolean principal, float x, float y, float lado) {
    }

    private boolean forzado = false;
    private boolean quitado = false;

    private boolean conEnlaces = true;

    private boolean horno = false;
    private Boolean esHornoListo = null;

    private boolean principalPropio = false;

    private ItemEnImagen materialHorno = null;
    private boolean materialHornoListo = false;

    private float escala = -1.0F;

    private String nombre = null;
    private int colorNombre = ItemMenu.COLOR_NOMBRE;

    private float nombreX = Float.NaN;
    private float nombreY = Float.NaN;
    private float nombreEscala = -1.0F;

    private boolean conItemPrincipal = MOSTRAR_ITEM_PRINCIPAL;
    private float principalX = ITEM_PRINCIPAL_X;
    private float principalY = ITEM_PRINCIPAL_Y;
    private float principalTamanio = ITEM_PRINCIPAL_TAMANIO;

    private boolean conReceta = RECETA_AUTOMATICA;
    private float recetaX = RECETA_X;
    private float recetaY = RECETA_Y;

    private final List<ItemEnMenu> items = new ArrayList<>();
    private final List<TextoEnMenu> textos = new ArrayList<>();

    private List<FormattedCharSequence> nombreListo = null;
    private float nombreEscalaLista = 1.0F;
    private float escalaDelNombreListo = -1.0F;

    private final List<List<Component>> textosListos = new ArrayList<>();

    void forzar() {
        this.forzado = true;
        this.quitado = false;
    }

    void quitar() {
        this.quitado = true;
        this.forzado = false;
    }

    void escala(float escala) {
        this.escala = escala;
    }

    void nombre(String texto, int color) {
        this.nombre = texto;
        this.colorNombre = color;
        this.nombreListo = null;
    }

    void nombreMueve(float x, float y) {
        this.nombreX = x;
        this.nombreY = y;
    }

    void nombreEscala(float escala) {
        this.nombreEscala = escala;
        this.nombreListo = null;
    }

    void itemPrincipal(float x, float y, float tamanio) {
        this.conItemPrincipal = true;
        this.principalPropio = true;
        this.principalX = x;
        this.principalY = y;
        this.principalTamanio = tamanio;
    }

    void sinItemPrincipal() {
        this.conItemPrincipal = false;
    }

    void sinReceta() {
        this.conReceta = false;
    }

    void recetaMueve(float x, float y) {
        this.recetaX = x;
        this.recetaY = y;
    }

    void item(ItemStack stack, float x, float y, float escala) {
        this.items.add(new ItemEnMenu(stack, x, y, escala));
    }

    void texto(String texto, float x, float y, float escala) {
        this.textos.add(new TextoEnMenu(texto, x, y, escala));
        this.textosListos.clear();
    }

    void sinEnlaces() {
        this.conEnlaces = false;
    }

    void horno() {
        this.horno = true;
        this.esHornoListo = true;
    }

    /** true si este render usa el fondo de horno (por .menuHorno() o por estar en ITEMS_HORNO). */
    public boolean esHorno(ItemMenu entrada) {
        if (this.esHornoListo == null) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(entrada.getStack().getItem());
            this.esHornoListo = this.horno || (id != null && SET_HORNO.contains(id.toString()));
        }
        return this.esHornoListo;
    }

    /** El material del horno: el primer item de la receta que no sea combustible. */
    @Nullable
    private ItemEnImagen materialDelHorno(ItemMenu entrada) {
        if (this.materialHornoListo) return this.materialHorno;

        ItemEnImagen primero = null;
        ItemEnImagen elegido = null;

        for (ItemEnImagen enReceta : entrada.getImagen().getItems()) {
            if (enReceta.stack().isEmpty()) continue;
            if (primero == null) primero = enReceta;

            if (!HORNO_SALTAR_COMBUSTIBLE || ForgeHooks.getBurnTime(enReceta.stack(), RecipeType.SMELTING) <= 0) {
                elegido = enReceta;
                break;
            }
        }

        this.materialHorno = elegido != null ? elegido : primero;
        this.materialHornoListo = true;
        return this.materialHorno;
    }

    public int anchoDe(ItemMenu entrada) {
        return esHorno(entrada) ? HORNO_ANCHO : TEXTURA_ANCHO;
    }

    public int altoDe(ItemMenu entrada) {
        return esHorno(entrada) ? HORNO_ALTO : TEXTURA_ALTO;
    }

    /** false si a este menu se le puso menuSinEnlaces(): sus items no llevan a otros menus. */
    public boolean tieneEnlaces() {
        return this.conEnlaces;
    }

    boolean activo(boolean tieneImagen) {
        if (this.quitado) return false;
        if (this.forzado) return true;
        return MENUS_AUTOMATICOS && tieneImagen;
    }

    public float getEscalaPropia() {
        return this.escala;
    }

    @Nullable
    public Encima dibujar(GuiGraphics g, Font fuente, ItemMenu entrada, int x, int y, float esc,
                          int mouseX, int mouseY) {

        boolean deHorno = esHorno(entrada);

        int texAncho = deHorno ? HORNO_ANCHO : TEXTURA_ANCHO;
        int texAlto = deHorno ? HORNO_ALTO : TEXTURA_ALTO;

        g.blit(deHorno ? TEXTURA_HORNO : TEXTURA, x, y, Math.round(texAncho * esc), Math.round(texAlto * esc),
                0.0F, 0.0F, texAncho, texAlto, texAncho, texAlto);

        if (MOSTRAR_NOMBRE) dibujarNombre(g, fuente, entrada, x, y, esc, deHorno);

        ItemStack senalado = null;
        boolean senaladoPrincipal = false;
        float[] zona = null;

        if (deHorno) {
            if (this.conItemPrincipal) {
                float[] r = dibujarItem(g, fuente, entrada.getStack(), x, y, esc,
                        this.principalPropio ? this.principalX : HORNO_RESULTADO_X,
                        this.principalPropio ? this.principalY : HORNO_RESULTADO_Y,
                        this.principalPropio ? this.principalTamanio : HORNO_RESULTADO_TAMANIO,
                        entrada.tieneBarra(), entrada.tieneCantidad());
                if (r != null && adentro(mouseX, mouseY, r)) {
                    senalado = entrada.getStack();
                    senaladoPrincipal = true;
                    zona = r;
                }
            }

            ItemEnImagen material = this.conReceta ? materialDelHorno(entrada) : null;
            if (material != null) {
                float[] r = dibujarItem(g, fuente, material.stack(), x, y, esc,
                        HORNO_MATERIAL_X, HORNO_MATERIAL_Y, HORNO_MATERIAL_TAMANIO * material.escala(),
                        false, ITEMS_CANTIDAD);
                if (r != null && adentro(mouseX, mouseY, r)) {
                    senalado = material.stack();
                    senaladoPrincipal = false;
                    zona = r;
                }
            }
        }

        if (!deHorno && this.conItemPrincipal) {
            float[] r = dibujarItem(g, fuente, entrada.getStack(), x, y, esc,
                    this.principalX, this.principalY, this.principalTamanio,
                    entrada.tieneBarra(), entrada.tieneCantidad());
            if (r != null && adentro(mouseX, mouseY, r)) {
                senalado = entrada.getStack();
                senaladoPrincipal = true;
                zona = r;
            }
        }

        if (!deHorno && this.conReceta && entrada.getImagen().usaTexturaPorDefecto()) {
            for (ItemEnImagen enReceta : entrada.getImagen().getItems()) {
                if (enReceta.stack().isEmpty()) continue;

                int col = celda(enReceta.x());
                int fila = celda(enReceta.y());

                float[] r = dibujarItem(g, fuente, enReceta.stack(), x, y, esc,
                        this.recetaX + col * RECETA_PASO, this.recetaY + fila * RECETA_PASO,
                        ITEMS_TAMANIO * enReceta.escala(), false, ITEMS_CANTIDAD);
                if (r != null && adentro(mouseX, mouseY, r)) {
                    senalado = enReceta.stack();
                    senaladoPrincipal = false;
                    zona = r;
                }
            }
        }

        for (ItemEnMenu extra : this.items) {
            if (extra.stack().isEmpty()) continue;

            float[] r = dibujarItem(g, fuente, extra.stack(), x, y, esc,
                    extra.x(), extra.y(), ITEMS_TAMANIO * extra.escala(), false, ITEMS_CANTIDAD);
            if (r != null && adentro(mouseX, mouseY, r)) {
                senalado = extra.stack();
                senaladoPrincipal = false;
                zona = r;
            }
        }

        dibujarTextos(g, fuente, x, y, esc);

        if (zona == null) return null;

        resaltar(g, zona[0], zona[1], zona[2], COLOR_ITEM_SOBRE);

        return new Encima(senalado, senaladoPrincipal, zona[0], zona[1], zona[2]);
    }

    /** Pinta un cuadro de color encima de un item (no hace nada si el color no tiene alpha). */
    static void resaltar(GuiGraphics g, float x, float y, float lado, int color) {
        if ((color >>> 24) == 0) return;

        g.pose().pushPose();
        g.pose().translate(x, y, 300.0F);
        g.pose().scale(lado / 16.0F, lado / 16.0F, 1.0F);
        g.fillGradient(RenderType.guiOverlay(), 0, 0, 16, 16, color, color, 0);
        g.pose().popPose();
    }

    private static int celda(float posicion) {
        int c = Math.round((posicion - RECETA_ORIGEN) / RECETA_PASO_ORIGINAL);
        return Math.max(0, Math.min(2, c));
    }

    private static boolean adentro(int mouseX, int mouseY, float[] r) {
        return mouseX >= r[0] && mouseX < r[0] + r[2] && mouseY >= r[1] && mouseY < r[1] + r[2];
    }

    @Nullable
    private static float[] dibujarItem(GuiGraphics g, Font fuente, ItemStack stack, int x, int y, float esc,
                                       float itemX, float itemY, float tamanio,
                                       boolean barra, boolean cantidad) {
        if (stack.isEmpty() || tamanio <= 0.0F) return null;

        float tamanioFinal = tamanio * Math.max(0.01F, ESCALA_ITEMS);
        float centrar = (tamanioFinal - tamanio) / 2.0F;

        float gx = x + (itemX + ITEMS_OFFSET_X - centrar) * esc;
        float gy = y + (itemY + ITEMS_OFFSET_Y - centrar) * esc;
        float lado = tamanioFinal * esc;
        float escalaItem = lado / 16.0F;

        g.pose().pushPose();
        g.pose().translate(gx, gy, 0.0F);
        g.pose().scale(escalaItem, escalaItem, 1.0F);

        g.renderItem(stack, 0, 0);
        MenuSeccionScreen.decorar(g, fuente, stack, barra, cantidad);

        g.pose().popPose();

        return new float[]{gx, gy, lado};
    }

    private void dibujarNombre(GuiGraphics g, Font fuente, ItemMenu entrada, int x, int y, float esc,
                               boolean deHorno) {
        if (this.nombreListo == null || this.escalaDelNombreListo != esc) {
            prepararNombre(fuente, entrada, esc);
        }
        if (this.nombreListo.isEmpty()) return;

        float s = this.nombreEscalaLista;
        float centroX = x + (Float.isNaN(this.nombreX) ? (deHorno ? HORNO_NOMBRE_X : NOMBRE_X) : this.nombreX) * esc;
        float centroY = y + (Float.isNaN(this.nombreY) ? (deHorno ? HORNO_NOMBRE_Y : NOMBRE_Y) : this.nombreY) * esc;

        int n = this.nombreListo.size();
        float altoTotal = (n * fuente.lineHeight - 1 + (n - 1) * NOMBRE_HUECO_LINEAS) * s;
        float arriba = centroY - altoTotal / 2.0F;

        for (int i = 0; i < n; i++) {
            FormattedCharSequence linea = this.nombreListo.get(i);
            float ancho = fuente.width(linea) * s;

            g.pose().pushPose();
            g.pose().translate(centroX - ancho / 2.0F, arriba + i * (fuente.lineHeight + NOMBRE_HUECO_LINEAS) * s, 0.0F);
            g.pose().scale(s, s, 1.0F);
            g.drawString(fuente, linea, 0, 0, 0xFFFFFF, NOMBRE_SOMBRA);
            g.pose().popPose();
        }
    }

    private void prepararNombre(Font fuente, ItemMenu entrada, float esc) {
        Component nombre = nombreDe(entrada);

        float maximo = (this.nombreEscala > 0.0F ? this.nombreEscala : NOMBRE_ESCALA) * esc;
        float anchoMax = NOMBRE_ANCHO_MAXIMO * esc;
        float altoMax = NOMBRE_ALTO_MAXIMO * esc;

        int ancho = Math.max(1, fuente.width(nombre));
        int altoUna = fuente.lineHeight - 1;

        float unaLinea = Math.min(maximo, Math.min(anchoMax / ancho, altoMax / altoUna));

        List<FormattedCharSequence> lineas = List.of(nombre.getVisualOrderText());
        float elegida = unaLinea;

        if (NOMBRE_DOS_LINEAS && unaLinea < maximo) {
            int objetivo = (int) Math.ceil(ancho / 2.0D) + 2;
            List<FormattedCharSequence> partidas = fuente.split(nombre, objetivo);

            while (partidas.size() > 2 && objetivo < ancho) {
                objetivo += 4;
                partidas = fuente.split(nombre, objetivo);
            }

            if (partidas.size() == 2) {
                int anchoPartido = 1;
                for (FormattedCharSequence p : partidas) anchoPartido = Math.max(anchoPartido, fuente.width(p));

                int altoDos = 2 * fuente.lineHeight - 1 + NOMBRE_HUECO_LINEAS;
                float dosLineas = Math.min(maximo, Math.min(anchoMax / anchoPartido, altoMax / altoDos));

                if (dosLineas > unaLinea * 1.1F) {
                    lineas = partidas;
                    elegida = dosLineas;
                }
            }
        }

        this.nombreListo = lineas;
        this.nombreEscalaLista = elegida;
        this.escalaDelNombreListo = esc;
    }

    private Component nombreDe(ItemMenu entrada) {
        if (this.nombre != null) return unir(ModTooltips.formatear(ModTooltips.hex(this.colorNombre) + this.nombre));

        Component propio = entrada.getNombrePropio();
        if (propio != null) return propio;

        ItemStack stack = entrada.getStack();
        List<Component> lineas = Screen.getTooltipFromItem(Minecraft.getInstance(), stack);
        return lineas.isEmpty() ? stack.getHoverName() : lineas.get(0);
    }

    private static Component unir(List<Component> partes) {
        if (partes.isEmpty()) return Component.empty();
        if (partes.size() == 1) return partes.get(0);

        MutableComponent junto = Component.empty();
        for (int i = 0; i < partes.size(); i++) {
            if (i > 0) junto.append(" ");
            junto.append(partes.get(i));
        }
        return junto;
    }

    private void dibujarTextos(GuiGraphics g, Font fuente, int x, int y, float esc) {
        if (this.textos.isEmpty()) return;

        if (this.textosListos.size() != this.textos.size()) {
            this.textosListos.clear();
            for (TextoEnMenu t : this.textos) this.textosListos.add(ModTooltips.formatear(t.texto()));
        }

        for (int i = 0; i < this.textos.size(); i++) {
            TextoEnMenu t = this.textos.get(i);
            float s = t.escala() * esc;

            float ty = y + t.y() * esc;
            for (Component linea : this.textosListos.get(i)) {
                g.pose().pushPose();
                g.pose().translate(x + t.x() * esc, ty, 0.0F);
                g.pose().scale(s, s, 1.0F);
                g.drawString(fuente, linea, 0, 0, 0xFFFFFF, TEXTO_SOMBRA);
                g.pose().popPose();

                ty += fuente.lineHeight * s;
            }
        }
    }
}