package net.saullmc.pezntz.client.sonido;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.entity.custom.Lancha;
import net.saullmc.pezntz.entity.custom.Motocicleta;
import net.saullmc.pezntz.entity.custom.VehiculoBase;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SonidosVehiculos {

    public static final boolean SONIDO_BICICLETA = true;

    public static final double DISTANCIA_SONIDO = 48.0D;

    public static final int TICKS_ESPERA_ARRANQUE = 18;

    public static final float TONO_QUAD = 1.0F;
    public static final float TONO_MOTOCICLETA = 1.12F;
    public static final float TONO_LANCHA = 0.85F;

    private static final Map<VehiculoBase, SonidoVehiculo> SONANDO = new WeakHashMap<>();
    private static final Map<VehiculoBase, Boolean> ESTABA_ENCENDIDO = new WeakHashMap<>();

    @SubscribeEvent
    public static void alTick(TickEvent.ClientTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            SONANDO.clear();
            ESTABA_ENCENDIDO.clear();
            return;
        }
        if (mc.isPaused()) return;

        if (mc.level.getGameTime() % 5 != 0) return;
        SONANDO.values().removeIf(sonido -> sonido.isStopped() || !mc.getSoundManager().isActive(sonido));

        AABB zona = mc.player.getBoundingBox().inflate(DISTANCIA_SONIDO);
        for (VehiculoBase vehiculo : mc.level.getEntitiesOfClass(VehiculoBase.class, zona)) {
            boolean bicicleta = !vehiculo.usaCombustible();
            boolean encendido = vehiculo.estaEncendido() && vehiculo.tieneCombustible() && vehiculo.isAlive();
            Boolean antes = ESTABA_ENCENDIDO.put(vehiculo, encendido);

            if (SONANDO.containsKey(vehiculo)) continue;

            if (bicicleta) {
                if (!SONIDO_BICICLETA || !seMueve(vehiculo)) continue;
                iniciar(mc, vehiculo, new SonidoVehiculo(vehiculo, true, 1.0F, 0));
            } else if (encendido) {
                int espera = Boolean.FALSE.equals(antes) ? TICKS_ESPERA_ARRANQUE : 0;
                iniciar(mc, vehiculo, new SonidoVehiculo(vehiculo, false, tonoDe(vehiculo), espera));
            }
        }
    }

    private static void iniciar(Minecraft mc, VehiculoBase vehiculo, SonidoVehiculo sonido) {
        SONANDO.put(vehiculo, sonido);
        mc.getSoundManager().play(sonido);
    }

    private static boolean seMueve(VehiculoBase vehiculo) {
        double dx = vehiculo.getX() - vehiculo.xo;
        double dz = vehiculo.getZ() - vehiculo.zo;
        return dx * dx + dz * dz > 1.0E-4D;
    }

    private static float tonoDe(VehiculoBase vehiculo) {
        if (vehiculo instanceof Motocicleta) return TONO_MOTOCICLETA;
        if (vehiculo instanceof Lancha) return TONO_LANCHA;
        return TONO_QUAD;
    }
}