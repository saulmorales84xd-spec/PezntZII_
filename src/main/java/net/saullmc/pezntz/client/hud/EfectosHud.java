package net.saullmc.pezntz.client.hud;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EfectosHud {

    public static final int HUECO_HOTBAR = 33;

    public static final int ESPACIO = 25;

    public static final int OFFSET_Y = 0;

    public static final int MARGEN_IZQUIERDO = 2;

    @SubscribeEvent
    public static void alDibujarHud(RenderGuiOverlayEvent.Pre evento) {
        if (!evento.getOverlay().id().equals(VanillaGuiOverlay.POTION_ICONS.id())) return;
        evento.setCanceled(true);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Collection<MobEffectInstance> activos = mc.player.getActiveEffects();
        if (activos.isEmpty()) return;

        if (mc.screen instanceof EffectRenderingInventoryScreen<?> inventario && inventario.canSeeEffects()) return;

        List<MobEffectInstance> lista = new ArrayList<>();
        List<MobEffectInstance> ordenados = Ordering.natural().reverse().sortedCopy(activos);
        for (MobEffectInstance efecto : ordenados) {
            if (efecto.getEffect().isBeneficial() && seVe(efecto)) lista.add(efecto);
        }
        for (MobEffectInstance efecto : ordenados) {
            if (!efecto.getEffect().isBeneficial() && seVe(efecto)) lista.add(efecto);
        }
        if (lista.isEmpty()) return;

        GuiGraphics g = evento.getGuiGraphics();
        int ancho = evento.getWindow().getGuiScaledWidth();
        int alto = evento.getWindow().getGuiScaledHeight();

        int derecha = ancho / 2 - 91 - HUECO_HOTBAR;
        int porFila = Math.max(1, (derecha - MARGEN_IZQUIERDO) / ESPACIO);
        int yBase = alto - 24 + OFFSET_Y;

        RenderSystem.enableBlend();
        List<Runnable> iconos = new ArrayList<>();

        for (int i = 0; i < lista.size(); i++) {
            MobEffectInstance efecto = lista.get(i);
            int x = derecha - 24 - (i % porFila) * ESPACIO;
            int y = yBase - (i / porFila) * 26;
            float alfa = 1.0F;

            if (efecto.isAmbient()) {
                g.blit(AbstractContainerScreen.INVENTORY_LOCATION, x, y, 165, 166, 24, 24);
            } else {
                g.blit(AbstractContainerScreen.INVENTORY_LOCATION, x, y, 141, 166, 24, 24);
                if (efecto.endsWithin(200)) {
                    int duracion = efecto.getDuration();
                    int resto = 10 - duracion / 20;
                    alfa = Mth.clamp((float) duracion / 10.0F / 5.0F, 0.0F, 0.5F)
                            + Mth.cos((float) duracion * (float) Math.PI / 5.0F) * Mth.clamp((float) resto / 10.0F * 0.25F, 0.0F, 0.25F);
                }
            }

            if (IClientMobEffectExtensions.of(efecto).renderGuiIcon(efecto, mc.gui, g, x, y, 0, alfa)) continue;

            TextureAtlasSprite icono = mc.getMobEffectTextures().get(efecto.getEffect());
            float alfaFinal = alfa;
            iconos.add(() -> {
                g.setColor(1.0F, 1.0F, 1.0F, alfaFinal);
                g.blit(x + 3, y + 3, 0, 18, 18, icono);
                g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            });
        }

        iconos.forEach(Runnable::run);
    }

    private static boolean seVe(MobEffectInstance efecto) {
        return efecto.showIcon() && IClientMobEffectExtensions.of(efecto).isVisibleInGui(efecto);
    }
}