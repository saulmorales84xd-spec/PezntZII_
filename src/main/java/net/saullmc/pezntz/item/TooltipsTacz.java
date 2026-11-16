package net.saullmc.pezntz.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.saullmc.pezntz.PezntZMod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.saullmc.pezntz.item.ModTooltips.*;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT)
public class TooltipsTacz {

    public static final int CAJA_HIERRO = 0;
    public static final int CAJA_ORO = 1;
    public static final int CAJA_DIAMANTE = 2;

    public static final boolean NOMBRE_EN_LA_MANO = true;

    public static final boolean QUITAR_DIBUJO_TACZ = false;

    /** true = todas las balas de TACZ llevan las lineas de balas(...) en su tooltip, sin cambiarles el nombre. */
    public static final boolean TOOLTIP_BALAS = true;

    private static final ResourceLocation ID_CAJA = new ResourceLocation("tacz", "ammo_box");
    private static final ResourceLocation ID_BALA = new ResourceLocation("tacz", "ammo");

    private record Texto(String nombre, int color, String[] lineas) {
    }

    private static final Map<Integer, Texto> CAJAS = new HashMap<>();
    private static final Map<String, Texto> BALAS = new HashMap<>();

    private static final Map<Texto, Component> NOMBRES = new HashMap<>();
    private static final Map<Texto, List<Component>> LINEAS = new HashMap<>();

    private static boolean registrado = false;

    private static String[] lineasBalas = new String[0];
    private static List<Component> lineasBalasListas = null;

    private static final Map<String, String[]> LINEAS_POR_BALA = new HashMap<>();
    private static final Map<String, List<Component>> LINEAS_POR_BALA_LISTAS = new HashMap<>();

    public static void caja(int nivel, String nombre, int color, String... lineas) {
        CAJAS.put(nivel, new Texto(nombre, color, lineas));
    }

    public static void bala(String calibre, String nombre, int color, String... lineas) {
        String id = calibre.contains(":") ? calibre : "tacz:" + calibre;
        BALAS.put(id, new Texto(nombre, color, lineas));
    }

    /** Lineas que salen debajo del nombre en todas las balas que no tengan las suyas (el nombre no cambia). */
    public static void balas(String... lineas) {
        lineasBalas = lineas;
        lineasBalasListas = null;
    }

    /**
     * Tooltip propio de una bala (sin cambiarle el nombre). Esa bala ya no usa las lineas de balas(...).
     * Ejemplo: lineasBala("9mm", GRIS + "Bala ligera.", "Armas: " + ITEMS + "Glock 17");
     */
    public static void lineasBala(String calibre, String... lineas) {
        String id = calibre.contains(":") ? calibre : "tacz:" + calibre;
        LINEAS_POR_BALA.put(id, lineas);
        LINEAS_POR_BALA_LISTAS.remove(id);
    }

    public static void registrarTodos() {

        caja(CAJA_HIERRO, "Caja de Munición Pequeña [☆]", 0x6b8178,
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja hasta",
                "tus balas en el inventario.",
                KEYS + "[Click Derecho] " + GRIS + "sobre las balas con la caja",
                "para guardarlas.",
                "",
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja con",
                "balas a un lugar vacio en tu inventario.",
                KEYS + "[Click Derecho] " + GRIS + "para retirarlas de la caja.",
                "",
                ROJO_OSCURO + "Importante: " + GRIS + "Solamente puedes guardar un",
                "tipo de balas.",
                "",
                "Capacidad: " + NUM + "180 Balas");

        caja(CAJA_ORO, "Caja de Munición Mediana [☆☆]", 0x6b8178,
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja hasta",
                "tus balas en el inventario.",
                KEYS + "[Click Derecho] " + GRIS + "sobre las balas con la caja",
                "para guardarlas.",
                "",
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja con",
                "balas a un lugar vacio en tu inventario.",
                KEYS + "[Click Derecho] " + GRIS + "para retirarlas de la caja.",
                "",
                ROJO_OSCURO + "Importante: " + GRIS + "Solamente puedes guardar un",
                "tipo de balas.",
                "",
                "Capacidad: " + NUM + "360 Balas");

        caja(CAJA_DIAMANTE, "Caja de Munición Grande [☆☆☆]", 0x6b8178,
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja hasta",
                "tus balas en el inventario.",
                KEYS + "[Click Derecho] " + GRIS + "sobre las balas con la caja",
                "para guardarlas.",
                "",
                KEYS + "[Click Izquierdo] " + GRIS + "para arrastrar la caja con",
                "balas a un lugar vacio en tu inventario.",
                KEYS + "[Click Derecho] " + GRIS + "para retirarlas de la caja.",
                "",
                ROJO_OSCURO + "Importante: " + GRIS + "Solamente puedes guardar un",
                "tipo de balas.",
                "",
                "Capacidad: " + NUM + "540 Balas");

        balas(KEYS + "[R] " + GRIS + "para recargar el arma que tengas",
                "en la mano si usa este calibre.",
                "",
                "Se pueden guardar en una " + ITEMS + "Caja de Munición" + GRIS + ":",
                KEYS + "[Click Derecho] " + GRIS + "sobre estas balas con",
                "la caja agarrada.",
                "",
                ROJO_OSCURO + "Importante: " + GRIS + "Solamente sirven para",
                "armas de su mismo calibre.");

        // Cada bala con su propio tooltip. Para cambiar uno, edita sus lineas; para que una bala
        // vuelva a usar el tooltip general de arriba, borra su lineasBala(...).

        lineasBala("9mm",
                GRIS + "Bala ligera de pistola y subfusil.",
                "Poco retroceso y fácil de encontrar.",
                "",
                "Armas: " + ITEMS + "Glock 17" + GRIS + ", " + ITEMS + "MP5A5" + GRIS + ", " + ITEMS + "UZI");

        lineasBala("45acp",
                GRIS + "Bala gruesa de pistola y subfusil.",
                "Pega más fuerte que la de " + NUM + "9mm" + GRIS + ".",
                "",
                "Armas: " + ITEMS + "M1911" + GRIS + ", " + ITEMS + "UMP45");

        lineasBala("22wmr",
                GRIS + "Bala pequeña de revólver.",
                "Hace poco daño pero casi no patea.",
                "",
                "Arma: " + ITEMS + "Revólver .22 Modelo 943");

        lineasBala("357mag",
                GRIS + "Bala Magnum de pistola.",
                "Buen daño a corta distancia.",
                "",
                "Arma: " + ITEMS + "Desert Eagle .357 Dorada");

        lineasBala("50ae",
                GRIS + "Bala enorme de pistola.",
                "Mucho daño y mucho retroceso.",
                "",
                "Arma: " + ITEMS + "Desert Eagle .50");

        lineasBala("500mag",
                GRIS + "De las balas de revólver más potentes.",
                "Cada disparo cuenta.",
                "",
                "Arma: " + ITEMS + "Taurus Raging Hunter");

        lineasBala("12g",
                GRIS + "Cartucho de escopeta.",
                "Suelta varios perdigones: brutal de cerca.",
                "",
                "Armas: " + ITEMS + "DB-2 Durin" + GRIS + ", " + ITEMS + "M870" + GRIS + ",",
                ITEMS + "SPAS-12" + GRIS + ", " + ITEMS + "M1014");

        lineasBala("57x28",
                GRIS + "Bala pequeña y muy rápida.",
                "Buena para atravesar armaduras.",
                "",
                "Arma: " + ITEMS + "P90");

        lineasBala("556x45",
                GRIS + "Bala de rifle de asalto.",
                "La que más armas usan.",
                "",
                "Armas: " + ITEMS + "M16A1" + GRIS + ", " + ITEMS + "SCAR-L" + GRIS + ", " + ITEMS + "M4A1" + GRIS + ",",
                ITEMS + "AUG" + GRIS + ", " + ITEMS + "M249" + GRIS + ", " + ITEMS + "HK-416A5" + GRIS + ",",
                ITEMS + "SPR-15 HB" + GRIS + ", " + ITEMS + "G36K");

        lineasBala("762x39",
                GRIS + "Bala pesada de rifle de asalto.",
                "Más daño que la " + NUM + "5.56" + GRIS + ", pero patea más.",
                "",
                "Arma: " + ITEMS + "AKM");

        lineasBala("792x57",
                GRIS + "Bala de rifle de cerrojo.",
                "Potente y precisa.",
                "",
                "Arma: " + ITEMS + "Kar98k");

        lineasBala("338",
                GRIS + "Bala de francotirador.",
                "Hecha para disparos muy lejanos.",
                "",
                "Arma: " + ITEMS + "AWM");

        lineasBala("50bmg",
                GRIS + "Bala de rifle antimaterial.",
                "La más destructiva de todas.",
                "",
                "Arma: " + ITEMS + "M95");

        lineasBala("rpg_rocket",
                GRIS + "Cohete explosivo.",
                "Daña todo lo que esté cerca: aléjate",
                "antes de disparar.",
                "",
                "Arma: " + ITEMS + "RPG-7");

    }

    private static void asegurar() {
        if (registrado) return;
        registrado = true;
        registrarTodos();
    }

    @Nullable
    private static Texto buscar(ItemStack stack) {
        if (stack.isEmpty()) return null;

        asegurar();

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return null;

        CompoundTag tag = stack.getTag();

        if (id.equals(ID_CAJA)) {
            if (tag != null && (tag.getBoolean("Creative") || tag.getBoolean("AllTypeCreative"))) return null;

            int nivel = tag == null ? 0 : tag.getInt("Level");
            return CAJAS.get(nivel);
        }

        if (id.equals(ID_BALA)) {
            if (tag == null || !tag.contains("AmmoId")) return null;
            return BALAS.get(tag.getString("AmmoId"));
        }

        return null;
    }

    @Nullable
    public static Component nombre(ItemStack stack) {
        Texto texto = buscar(stack);
        if (texto == null) return null;

        return NOMBRES.computeIfAbsent(texto, t -> {
            List<Component> partes = formatear(hex(t.color()) + t.nombre());
            if (partes.isEmpty()) return Component.literal(t.nombre());

            MutableComponent junto = Component.empty();
            for (int i = 0; i < partes.size(); i++) {
                if (i > 0) junto.append(" ");
                junto.append(partes.get(i));
            }
            return junto;
        });
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alTooltip(ItemTooltipEvent evento) {
        Texto texto = buscar(evento.getItemStack());
        if (texto == null) {
            if (TOOLTIP_BALAS && esBala(evento.getItemStack())) {
                ponerLineasBalas(evento.getItemStack(), evento.getToolTip());
            }
            return;
        }

        List<Component> tooltip = evento.getToolTip();
        tooltip.clear();

        tooltip.add(nombre(evento.getItemStack()));
        tooltip.addAll(LINEAS.computeIfAbsent(texto, t -> new ArrayList<>(formatear(t.lineas()))));
    }

    private static boolean esBala(ItemStack stack) {
        if (stack.isEmpty()) return false;

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return ID_BALA.equals(id);
    }

    private static void ponerLineasBalas(ItemStack stack, List<Component> tooltip) {
        asegurar();

        CompoundTag tag = stack.getTag();
        String id = tag == null ? "" : tag.getString("AmmoId");

        List<Component> lineas;
        String[] propias = LINEAS_POR_BALA.get(id);

        if (propias != null) {
            lineas = LINEAS_POR_BALA_LISTAS.computeIfAbsent(id, k -> new ArrayList<>(formatear(propias)));
        } else {
            if (lineasBalas.length == 0) return;
            if (lineasBalasListas == null) lineasBalasListas = new ArrayList<>(formatear(lineasBalas));
            lineas = lineasBalasListas;
        }

        tooltip.addAll(Math.min(1, tooltip.size()), lineas);
    }

    @SubscribeEvent
    public static void alJuntarTooltip(RenderTooltipEvent.GatherComponents evento) {
        if (!QUITAR_DIBUJO_TACZ) return;
        if (buscar(evento.getItemStack()) == null) return;

        evento.getTooltipElements().removeIf(e -> e.right().isPresent());
    }

    private static ItemStack ultimo = ItemStack.EMPTY;
    private static int tiempo = 0;

    @SubscribeEvent
    public static void alTick(TickEvent.ClientTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;

        ItemStack enMano = mc.player.getInventory().getSelected();

        if (enMano.isEmpty()) {
            tiempo = 0;
        } else if (!ultimo.isEmpty() && enMano.is(ultimo.getItem())
                && enMano.getHoverName().equals(ultimo.getHoverName())
                && ItemStack.isSameItemSameTags(enMano, ultimo)) {
            if (tiempo > 0) tiempo--;
        } else {
            tiempo = (int) (40.0D * mc.options.notificationDisplayTime().get());
        }

        ultimo = enMano.copy();
    }

    @SubscribeEvent
    public static void alDibujarNombre(RenderGuiOverlayEvent.Pre evento) {
        if (!NOMBRE_EN_LA_MANO) return;
        if (!evento.getOverlay().id().equals(VanillaGuiOverlay.ITEM_NAME.id())) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.gameMode.getPlayerMode() == GameType.SPECTATOR) return;

        Component nombre = nombre(mc.player.getInventory().getSelected());
        if (nombre == null) return;

        evento.setCanceled(true);

        if (tiempo <= 0 || ultimo.isEmpty()) return;

        GuiGraphics g = evento.getGuiGraphics();
        Font fuente = mc.font;

        int anchoPantalla = evento.getWindow().getGuiScaledWidth();
        int altoPantalla = evento.getWindow().getGuiScaledHeight();

        int subir = 59;
        if (mc.gui instanceof ForgeGui forge) subir = Math.max(59, Math.max(forge.leftHeight, forge.rightHeight));

        int ancho = fuente.width(nombre);
        int x = (anchoPantalla - ancho) / 2;
        int y = altoPantalla - subir;
        if (!mc.gameMode.canHurtPlayer()) y += 14;

        int alfa = Math.min(255, (int) (tiempo * 256.0F / 10.0F));
        if (alfa <= 0) return;

        g.fill(x - 2, y - 2, x + ancho + 2, y + fuente.lineHeight + 2, mc.options.getBackgroundColor(0));
        g.drawString(fuente, nombre, x, y, 0xFFFFFF | (alfa << 24));
    }
}