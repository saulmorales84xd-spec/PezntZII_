package net.saullmc.pezntz.waypoint;

import net.minecraft.resources.ResourceLocation;

public record TipoWaypoint(String id, String nombre, ResourceLocation textura, int texturaAncho, int texturaAlto,
                           double altura, int minutosContador) {

    public boolean tieneContador() {
        return this.minutosContador > 0;
    }

    public long ticksContador() {
        return this.minutosContador * 1200L;
    }
}