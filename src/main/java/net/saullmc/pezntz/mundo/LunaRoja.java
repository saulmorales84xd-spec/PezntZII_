package net.saullmc.pezntz.mundo;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.data.LunaRojaData;
import net.saullmc.pezntz.network.LunaRojaRed;

/**
 * Luna roja: con /pezntz lunaroja la siguiente noche el cielo se pone rojo desde el atardecer.
 * No manda mensajes. Solo cambia el cielo y la luna; la oscuridad del mundo no se toca.
 * Los colores y el dibujo estan en client/render/LunaRojaCielo.
 */
@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class LunaRoja {

    /** Hora del dia (ticks) en que el cielo empieza a ponerse rojo. El sol se mete a las 12000. */
    public static final int EMPIEZA = 11800;

    /** Hora en que el cielo ya quedo todo rojo. */
    public static final int ROJO_COMPLETO = 13600;

    /** Hora en que el rojo empieza a irse al amanecer. */
    public static final int EMPIEZA_A_IRSE = 22600;

    /** Hora en que ya se fue del todo y se acaba la luna roja. */
    public static final int TERMINA = 23800;

    public static boolean esDeNoche(long tiempoDelMundo) {
        long hora = Math.floorMod(tiempoDelMundo, 24000L);
        return hora >= EMPIEZA && hora < TERMINA;
    }

    /** La siguiente noche sera luna roja (si ya es de noche, la de manana). */
    public static void programar(MinecraftServer servidor) {
        LunaRojaData.get(servidor).programar(esDeNoche(servidor.overworld().getDayTime()));
    }

    public static void cancelar(MinecraftServer servidor) {
        LunaRojaData datos = LunaRojaData.get(servidor);
        boolean estaba = datos.activa();

        datos.cancelar();
        if (estaba) LunaRojaRed.enviarATodos(false);
    }

    @SubscribeEvent
    public static void alTickNivel(TickEvent.LevelTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END || evento.side != LogicalSide.SERVER) return;
        if (!(evento.level instanceof ServerLevel nivel) || nivel.dimension() != Level.OVERWORLD) return;

        LunaRojaData datos = LunaRojaData.get(nivel.getServer());
        boolean deNoche = esDeNoche(nivel.getDayTime());

        if (datos.activa()) {
            if (!deNoche) {
                datos.terminar();
                LunaRojaRed.enviarATodos(false);
            }
            return;
        }

        if (!datos.pendiente()) return;

        if (!deNoche) {
            datos.yaEsDeDia();
            return;
        }

        if (!datos.esperandoDia()) {
            datos.empezar();
            LunaRojaRed.enviarATodos(true);
        }
    }

    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent evento) {
        if (!(evento.getEntity() instanceof ServerPlayer jugador) || jugador.getServer() == null) return;

        LunaRojaRed.enviar(jugador, LunaRojaData.get(jugador.getServer()).activa());
    }
}
