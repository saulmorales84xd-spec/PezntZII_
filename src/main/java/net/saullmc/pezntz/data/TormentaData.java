package net.saullmc.pezntz.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda en el mundo si la lluvia actual es una tormenta electrica (para que no cambie al salir y entrar). */
public class TormentaData extends SavedData {

    private static final String NOMBRE = "pezntz_tormenta";

    private boolean llovia = false;
    private boolean electrica = false;

    public static TormentaData get(ServerLevel nivel) {
        return nivel.getServer().overworld().getDataStorage()
                .computeIfAbsent(TormentaData::cargar, TormentaData::new, NOMBRE);
    }

    public boolean llovia() {
        return this.llovia;
    }

    public boolean electrica() {
        return this.electrica;
    }

    /** Empieza una lluvia nueva y dice si sera electrica. */
    public void empezar(boolean electrica) {
        this.llovia = true;
        this.electrica = electrica;
        this.setDirty();
    }

    public void terminar() {
        if (!this.llovia && !this.electrica) return;

        this.llovia = false;
        this.electrica = false;
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Llovia", this.llovia);
        tag.putBoolean("Electrica", this.electrica);
        return tag;
    }

    private static TormentaData cargar(CompoundTag tag) {
        TormentaData datos = new TormentaData();
        datos.llovia = tag.getBoolean("Llovia");
        datos.electrica = tag.getBoolean("Electrica");
        return datos;
    }
}
