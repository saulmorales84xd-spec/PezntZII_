package net.saullmc.pezntz.waypoint;

import net.minecraft.resources.ResourceLocation;
import net.saullmc.pezntz.PezntZMod;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class TiposWaypoint {

    public static final double ALTURA = 1.0D;

    public static final Map<String, TipoWaypoint> TIPOS = new LinkedHashMap<>();

    public static final TipoWaypoint MINA_AZUFRE = registrar("mina_azufre", "Mina de azufre",
            "textures/item/marcador_minas_azufre.png", 16, 16, 0);

    public static final TipoWaypoint MINA_TITANIO = registrar("mina_titanio", "Mina de titanio",
            "textures/item/marcador_minas_titanio.png", 18, 16, 0);

    public static final TipoWaypoint LABORATORIO = registrar("laboratorio", "Laboratorio",
            "textures/item/laboratorio.png", 16, 16, 0);

    public static final TipoWaypoint CIUDAD = registrar("Ciudad", "Ciudad",
            "textures/item/ciudad.png", 16, 16, 0);

    public static final TipoWaypoint GASOLINERA = registrar("Gasolinera", "Gasolinera",
            "textures/item/gasolinera.png", 16, 16, 0);


    public static TipoWaypoint registrar(String id, String nombre, String textura, int texturaAncho, int texturaAlto,
                                         int minutosContador) {

        TipoWaypoint tipo = new TipoWaypoint(id, nombre, new ResourceLocation(PezntZMod.MOD_ID, textura),
                texturaAncho, texturaAlto, ALTURA, minutosContador);

        TIPOS.put(id, tipo);
        return tipo;
    }

    @Nullable
    public static TipoWaypoint get(String id) {
        return TIPOS.get(id);
    }

    public static String formatear(int ticks) {
        int segundos = (ticks + 19) / 20;
        if (segundos >= 3600) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", segundos / 3600, (segundos / 60) % 60, segundos % 60);
        }
        return String.format(Locale.ROOT, "%d:%02d", segundos / 60, segundos % 60);
    }
}