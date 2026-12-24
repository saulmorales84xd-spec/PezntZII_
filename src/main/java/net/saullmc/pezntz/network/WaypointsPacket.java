package net.saullmc.pezntz.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.saullmc.pezntz.waypoint.WaypointMundo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class WaypointsPacket {

    public record Dato(String nombre, String tipo, String dimension, int x, int y, int z, long fin) {
    }

    private final List<Dato> datos;

    public WaypointsPacket(List<WaypointMundo> waypoints) {
        this.datos = new ArrayList<>(waypoints.size());
        for (WaypointMundo w : waypoints) {
            this.datos.add(new Dato(w.nombre, w.tipo, w.dimension, w.pos.getX(), w.pos.getY(), w.pos.getZ(), w.fin));
        }
    }

    public WaypointsPacket(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        this.datos = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            this.datos.add(new Dato(buf.readUtf(), buf.readUtf(), buf.readUtf(),
                    buf.readInt(), buf.readInt(), buf.readInt(), buf.readLong()));
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(this.datos.size());
        for (Dato d : this.datos) {
            buf.writeUtf(d.nombre());
            buf.writeUtf(d.tipo());
            buf.writeUtf(d.dimension());
            buf.writeInt(d.x());
            buf.writeInt(d.y());
            buf.writeInt(d.z());
            buf.writeLong(d.fin());
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context contexto = supplier.get();

        contexto.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        net.saullmc.pezntz.client.WaypointsCliente.recibir(this.datos))
        );

        contexto.setPacketHandled(true);
        return true;
    }
}