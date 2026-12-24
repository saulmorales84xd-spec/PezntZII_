package net.saullmc.pezntz.waypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class WaypointMundo {

    public final String nombre;
    public final String tipo;
    public final String dimension;
    public final BlockPos pos;

    public long fin;

    public WaypointMundo(String nombre, String tipo, String dimension, BlockPos pos, long fin) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.dimension = dimension;
        this.pos = pos;
        this.fin = fin;
    }

    public CompoundTag guardar() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Nombre", this.nombre);
        tag.putString("Tipo", this.tipo);
        tag.putString("Dimension", this.dimension);
        tag.putLong("Pos", this.pos.asLong());
        tag.putLong("Fin", this.fin);
        return tag;
    }

    public static WaypointMundo cargar(CompoundTag tag) {
        return new WaypointMundo(tag.getString("Nombre"), tag.getString("Tipo"),
                tag.getString("Dimension"), BlockPos.of(tag.getLong("Pos")), tag.getLong("Fin"));
    }
}