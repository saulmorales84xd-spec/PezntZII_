package net.saullmc.pezntz.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.network.WaypointsPacket;
import net.saullmc.pezntz.waypoint.TipoWaypoint;
import net.saullmc.pezntz.waypoint.TiposWaypoint;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT)
public class WaypointsCliente {

    public record Waypoint(String nombre, TipoWaypoint tipo, String dimension, Vec3 ancla, long fin) {

        public int ticksRestantes(long ahora) {
            if (!this.tipo.tieneContador() || this.fin <= 0L) return 0;
            return (int) Math.max(0L, this.fin - ahora);
        }
    }

    private static List<Waypoint> waypoints = new ArrayList<>();

    public static void recibir(List<WaypointsPacket.Dato> datos) {
        List<Waypoint> nuevos = new ArrayList<>(datos.size());

        for (WaypointsPacket.Dato d : datos) {
            TipoWaypoint tipo = TiposWaypoint.get(d.tipo());
            if (tipo == null) continue;

            Vec3 ancla = new Vec3(d.x() + 0.5D, d.y() + tipo.altura(), d.z() + 0.5D);
            nuevos.add(new Waypoint(d.nombre(), tipo, d.dimension(), ancla, d.fin()));
        }

        waypoints = nuevos;
    }

    public static List<Waypoint> todos() {
        return waypoints;
    }

    public static List<Waypoint> enDimension(String dimension) {
        List<Waypoint> lista = new ArrayList<>();
        for (Waypoint w : waypoints) {
            if (w.dimension().equals(dimension)) lista.add(w);
        }
        return lista;
    }

    public static List<Waypoint> aqui() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        return enDimension(mc.level.dimension().location().toString());
    }

    @SubscribeEvent
    public static void alDesconectar(ClientPlayerNetworkEvent.LoggingOut evento) {
        waypoints = new ArrayList<>();
    }
}