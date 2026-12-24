package net.saullmc.pezntz.waypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.network.NetworkHandler;
import net.saullmc.pezntz.network.WaypointsPacket;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class WaypointsServidor extends SavedData {

    private static final String NOMBRE_DATOS = "pezntz_waypoints";

    private final Map<String, WaypointMundo> waypoints = new LinkedHashMap<>();

    public static WaypointsServidor de(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(WaypointsServidor::cargar,
                WaypointsServidor::new, NOMBRE_DATOS);
    }

    public List<WaypointMundo> lista() {
        return new ArrayList<>(this.waypoints.values());
    }

    @Nullable
    public WaypointMundo buscar(String nombre) {
        return this.waypoints.get(clave(nombre));
    }

    public String nombreLibre(String base) {
        if (!this.waypoints.containsKey(clave(base))) return base;

        int numero = 2;
        while (this.waypoints.containsKey(clave(base + " " + numero))) numero++;
        return base + " " + numero;
    }

    public WaypointMundo agregar(MinecraftServer server, TipoWaypoint tipo, String nombre, ServerLevel nivel,
                                 BlockPos pos) {

        long fin = tipo.tieneContador() ? ahora(server) + tipo.ticksContador() : 0L;

        WaypointMundo w = new WaypointMundo(nombre, tipo.id(), nivel.dimension().location().toString(), pos, fin);

        this.waypoints.put(clave(nombre), w);
        cambio(server);
        return w;
    }

    public boolean quitar(MinecraftServer server, String nombre) {
        if (this.waypoints.remove(clave(nombre)) == null) return false;

        cambio(server);
        return true;
    }

    public void reiniciar(MinecraftServer server, WaypointMundo w) {
        TipoWaypoint tipo = TiposWaypoint.get(w.tipo);
        w.fin = tipo != null && tipo.tieneContador() ? ahora(server) + tipo.ticksContador() : 0L;

        cambio(server);
    }

    private void cambio(MinecraftServer server) {
        this.setDirty();
        NetworkHandler.sendToAll(new WaypointsPacket(this.lista()));
    }

    private static String clave(String nombre) {
        return nombre.trim().toLowerCase(Locale.ROOT);
    }

    public static long ahora(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent evento) {
        if (!(evento.getEntity() instanceof ServerPlayer jugador)) return;

        MinecraftServer server = jugador.getServer();
        if (server == null) return;

        NetworkHandler.sendToPlayer(new WaypointsPacket(de(server).lista()), jugador);
    }

    @SubscribeEvent
    public static void alTick(TickEvent.ServerTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END) return;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 20 != 0) return;

        WaypointsServidor datos = de(server);
        if (datos.waypoints.isEmpty()) return;

        long ahora = ahora(server);
        boolean cambio = false;

        for (WaypointMundo w : datos.waypoints.values()) {
            TipoWaypoint tipo = TiposWaypoint.get(w.tipo);
            if (tipo == null) continue;

            if (!tipo.tieneContador()) {
                if (w.fin != 0L) {
                    w.fin = 0L;
                    cambio = true;
                }
                continue;
            }

            if (w.fin <= 0L || w.fin - ahora > tipo.ticksContador() || ahora >= w.fin) {
                w.fin = ahora + tipo.ticksContador();
                cambio = true;
            }
        }

        if (cambio) datos.cambio(server);
    }

    public static WaypointsServidor cargar(CompoundTag tag) {
        WaypointsServidor datos = new WaypointsServidor();

        ListTag lista = tag.getList("Waypoints", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            WaypointMundo w = WaypointMundo.cargar(lista.getCompound(i));
            if (!w.nombre.isEmpty()) datos.waypoints.put(clave(w.nombre), w);
        }

        return datos;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag lista = new ListTag();
        for (WaypointMundo w : this.waypoints.values()) lista.add(w.guardar());
        tag.put("Waypoints", lista);
        return tag;
    }
}