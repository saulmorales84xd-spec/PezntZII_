package net.saullmc.pezntz.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.saullmc.pezntz.entity.custom.VehiculoBase;

import java.util.function.Supplier;

public class RecargarVehiculoPacket {

    private final int vehiculoId;

    public RecargarVehiculoPacket(int vehiculoId) {
        this.vehiculoId = vehiculoId;
    }

    public RecargarVehiculoPacket(FriendlyByteBuf buf) {
        this.vehiculoId = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(this.vehiculoId);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            ServerPlayer jugador = context.getSender();
            if (jugador == null || !jugador.isShiftKeyDown() || jugador.isSpectator()) return;

            Entity entidad = jugador.level().getEntity(this.vehiculoId);
            if (!(entidad instanceof VehiculoBase vehiculo)) return;
            if (jugador.getVehicle() == vehiculo) return;

            double alcance = VehiculoBase.ALCANCE_RECARGA;
            if (vehiculo.getBoundingBox().distanceToSqr(jugador.getEyePosition()) > alcance * alcance) return;

            vehiculo.recargarConBidon(jugador);
        });

        context.setPacketHandled(true);
        return true;
    }
}