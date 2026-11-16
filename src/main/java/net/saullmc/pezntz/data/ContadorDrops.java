package net.saullmc.pezntz.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Contador de drops (Drop 1, Drop 2...). Se guarda en el mundo, asi que no se reinicia al salir. */
public class ContadorDrops extends SavedData {

    private static final String NOMBRE = "pezntz_contador_drops";

    private int ultimo = 0;

    public static ContadorDrops get(ServerLevel nivel) {
        return nivel.getServer().overworld().getDataStorage()
                .computeIfAbsent(ContadorDrops::cargar, ContadorDrops::new, NOMBRE);
    }

    /** Da el numero del siguiente drop (1, 2, 3...). */
    public static int siguiente(ServerLevel nivel) {
        ContadorDrops datos = get(nivel);
        datos.ultimo++;
        datos.setDirty();
        return datos.ultimo;
    }

    /** Vuelve a empezar: el siguiente drop sera el 1. */
    public static void reiniciar(ServerLevel nivel) {
        ContadorDrops datos = get(nivel);
        datos.ultimo = 0;
        datos.setDirty();
    }

    public static int ultimo(ServerLevel nivel) {
        return get(nivel).ultimo;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Ultimo", this.ultimo);
        return tag;
    }

    private static ContadorDrops cargar(CompoundTag tag) {
        ContadorDrops datos = new ContadorDrops();
        datos.ultimo = tag.getInt("Ultimo");
        return datos;
    }
}
