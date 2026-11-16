package net.saullmc.pezntz.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.saullmc.pezntz.PezntZMod;

import java.util.function.Supplier;

/**
 * Canal propio para avisar a los jugadores si la luna roja esta activa.
 * Va aparte de NetworkHandler para no tener que tocar ese archivo.
 */
public class LunaRojaRed {

    private static SimpleChannel canal;

    @Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Registro {

        @SubscribeEvent
        public static void alPreparar(FMLCommonSetupEvent evento) {
            evento.enqueueWork(LunaRojaRed::registrar);
        }
    }

    private static void registrar() {
        SimpleChannel nuevo = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(PezntZMod.MOD_ID, "luna_roja"))
                .networkProtocolVersion(() -> "1")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        nuevo.messageBuilder(Estado.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(Estado::new)
                .encoder(Estado::escribir)
                .consumerMainThread(Estado::manejar)
                .add();

        canal = nuevo;
    }

    public static void enviar(ServerPlayer jugador, boolean activa) {
        if (canal == null) return;
        canal.send(PacketDistributor.PLAYER.with(() -> jugador), new Estado(activa));
    }

    public static void enviarATodos(boolean activa) {
        if (canal == null) return;
        canal.send(PacketDistributor.ALL.noArg(), new Estado(activa));
    }

    public static class Estado {

        private final boolean activa;

        public Estado(boolean activa) {
            this.activa = activa;
        }

        public Estado(FriendlyByteBuf buf) {
            this.activa = buf.readBoolean();
        }

        public void escribir(FriendlyByteBuf buf) {
            buf.writeBoolean(this.activa);
        }

        public void manejar(Supplier<NetworkEvent.Context> contexto) {
            boolean valor = this.activa;
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    net.saullmc.pezntz.client.render.LunaRojaCielo.ponerActiva(valor));
            contexto.get().setPacketHandled(true);
        }
    }
}
