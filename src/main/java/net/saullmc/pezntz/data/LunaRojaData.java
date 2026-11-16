package net.saullmc.pezntz.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda en el mundo si hay una luna roja programada o activa (no se pierde al salir del mundo). */
public class LunaRojaData extends SavedData {

    private static final String NOMBRE = "pezntz_luna_roja";

    /** Se uso el comando y falta que llegue la noche. */
    private boolean pendiente = false;

    /** El comando se uso de noche: primero tiene que pasar el dia para que cuente la siguiente noche. */
    private boolean esperandoDia = false;

    /** La luna roja esta pasando ahora. */
    private boolean activa = false;

    public static LunaRojaData get(MinecraftServer servidor) {
        return servidor.overworld().getDataStorage()
                .computeIfAbsent(LunaRojaData::cargar, LunaRojaData::new, NOMBRE);
    }

    public boolean pendiente() {
        return this.pendiente;
    }

    public boolean esperandoDia() {
        return this.esperandoDia;
    }

    public boolean activa() {
        return this.activa;
    }

    public void programar(boolean esDeNoche) {
        this.pendiente = true;
        this.esperandoDia = esDeNoche;
        this.setDirty();
    }

    public void yaEsDeDia() {
        if (!this.esperandoDia) return;

        this.esperandoDia = false;
        this.setDirty();
    }

    public void empezar() {
        this.pendiente = false;
        this.esperandoDia = false;
        this.activa = true;
        this.setDirty();
    }

    public void terminar() {
        if (!this.activa) return;

        this.activa = false;
        this.setDirty();
    }

    public void cancelar() {
        this.pendiente = false;
        this.esperandoDia = false;
        this.activa = false;
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Pendiente", this.pendiente);
        tag.putBoolean("EsperandoDia", this.esperandoDia);
        tag.putBoolean("Activa", this.activa);
        return tag;
    }

    private static LunaRojaData cargar(CompoundTag tag) {
        LunaRojaData datos = new LunaRojaData();
        datos.pendiente = tag.getBoolean("Pendiente");
        datos.esperandoDia = tag.getBoolean("EsperandoDia");
        datos.activa = tag.getBoolean("Activa");
        return datos;
    }
}
