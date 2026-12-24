package net.saullmc.pezntz.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.entity.custom.VehiculoBase;
import net.saullmc.pezntz.item.custom.BidonGasolina;
import net.saullmc.pezntz.network.NetworkHandler;
import net.saullmc.pezntz.network.RecargarVehiculoPacket;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RecargaVehiculoOverlay {

    public static final int Y_DESDE_ABAJO = 90;

    public static final int ANCHO = 140;
    public static final int ALTO = 16;

    public static final int COLOR_FONDO = 0x88000000;

    public static final int COLOR_RELLENO = 0xFFFFFFFF;

    public static final int OFFSET_X = 0;
    public static final int OFFSET_Y = 0;

    public static final int TICKS_BARRA_LLENA = 10;

    private static int vehiculoId = -1;
    private static float combustibleInicial = 0.0F;
    private static float planeado = 0.0F;
    private static boolean terminada = false;
    private static int ticksBarraLlena = 0;

    @SubscribeEvent
    public static void alTick(TickEvent.ClientTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            reiniciar();
            return;
        }

        if (ticksBarraLlena > 0) ticksBarraLlena--;

        VehiculoBase vehiculo = objetivo(mc);

        if (vehiculo == null) {
            if (!terminada || ticksBarraLlena == 0) reiniciar();
            return;
        }

        if (vehiculo.getId() != vehiculoId) {
            empezar(mc.player, vehiculo);
        }

        if (planeado <= 0.0F || terminada) return;

        if (progreso(vehiculo) >= 1.0F) {
            terminada = true;
            ticksBarraLlena = TICKS_BARRA_LLENA;
            return;
        }

        NetworkHandler.sendToServer(new RecargarVehiculoPacket(vehiculo.getId()));
    }

    private static VehiculoBase objetivo(Minecraft mc) {
        LocalPlayer jugador = mc.player;
        if (mc.screen != null || jugador == null || jugador.isSpectator()) return null;
        if (!jugador.isShiftKeyDown() || !mc.options.keyUse.isDown()) return null;

        ItemStack enMano = jugador.getMainHandItem();
        if (!(enMano.getItem() instanceof BidonGasolina)) return null;

        Entity mirando = mc.crosshairPickEntity;
        if (!(mirando instanceof VehiculoBase vehiculo)) return null;
        if (!vehiculo.isAlive() || !vehiculo.usaCombustible() || vehiculo.combustibleInfinito()) return null;
        if (jugador.getVehicle() == vehiculo) return null;

        return vehiculo;
    }

    private static void empezar(LocalPlayer jugador, VehiculoBase vehiculo) {
        vehiculoId = vehiculo.getId();
        combustibleInicial = vehiculo.getCombustible();
        terminada = false;
        ticksBarraLlena = 0;

        float falta = Math.max(0.0F, vehiculo.getCombustibleMaximo() - vehiculo.getCombustible());
        int enBidon = BidonGasolina.getGasolina(jugador.getMainHandItem());

        if (enBidon <= 0) {
            planeado = 0.0F;
        } else if (jugador.getAbilities().instabuild) {
            planeado = falta;
        } else {
            planeado = Math.min(falta, enBidon);
        }

        if (planeado < 1.0F) planeado = 0.0F;
    }

    private static float progreso(VehiculoBase vehiculo) {
        if (planeado <= 0.0F) return 0.0F;
        float lleno = (vehiculo.getCombustible() - combustibleInicial) / planeado;
        return Math.max(0.0F, Math.min(1.0F, lleno));
    }

    private static void reiniciar() {
        vehiculoId = -1;
        combustibleInicial = 0.0F;
        planeado = 0.0F;
        terminada = false;
        ticksBarraLlena = 0;
    }

    public static final IGuiOverlay OVERLAY = (ForgeGui gui, GuiGraphics g, float partialTick, int ancho, int alto) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (vehiculoId < 0 || planeado <= 0.0F) return;

        float progreso;
        if (terminada) {
            if (ticksBarraLlena <= 0) return;
            progreso = 1.0F;
        } else {
            Entity entidad = mc.level.getEntity(vehiculoId);
            if (!(entidad instanceof VehiculoBase vehiculo)) return;
            progreso = progreso(vehiculo);
        }

        int centroX = ancho / 2 + OFFSET_X;
        int barY = alto - Y_DESDE_ABAJO + OFFSET_Y;

        int relleno = (int) (progreso * ANCHO);

        g.fill(centroX - ANCHO / 2, barY, centroX + ANCHO / 2, barY + ALTO, COLOR_FONDO);
        g.fill(centroX - relleno / 2, barY, centroX + relleno / 2, barY + ALTO, COLOR_RELLENO);
    };
}