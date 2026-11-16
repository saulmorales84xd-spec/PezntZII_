package net.saullmc.pezntz.client.screen.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;

import java.util.Set;

/**
 * Mientras el menu de la G esta abierto, todos los botones suenan como la hoja de un libro.
 * Cambia el sonido al momento de sonar, asi que sirve para todos los botones del menu (los de ahora y los que agregues).
 */
@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, value = Dist.CLIENT)
public class SonidoMenu {

    public static final boolean SONIDO_DE_LIBRO = true;

    public static final String SONIDO = "minecraft:item.book.page_turn";

    /** Los botones del juego suenan a 0.25; la hoja de libro se oye mas bajito, por eso va un poco mas alto. */
    public static final float VOLUMEN = 0.6F;
    public static final float TONO = 1.0F;

    /** Sonidos que no se cambian (el de abrir el menu con la G). */
    private static final Set<String> SIN_CAMBIAR = Set.of(
            "minecraft:ui.toast.in",
            "minecraft:ui.toast.out",
            "minecraft:ui.toast.challenge_complete");

    @SubscribeEvent
    public static void alSonar(PlaySoundEvent evento) {
        if (!SONIDO_DE_LIBRO) return;

        SoundInstance sonido = evento.getSound();
        if (sonido == null) return;

        if (!esMenuG(Minecraft.getInstance().screen)) return;

        if (sonido.getSource() != SoundSource.MASTER || !sonido.isRelative()) return;

        String id = sonido.getLocation().toString();
        if (id.equals(SONIDO) || SIN_CAMBIAR.contains(id)) return;

        SoundEvent libro = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation(SONIDO));
        if (libro == null) return;

        evento.setSound(SimpleSoundInstance.forUI(libro, TONO, VOLUMEN));
    }

    private static boolean esMenuG(Screen pantalla) {
        return pantalla instanceof MenuPrincipalScreen
                || pantalla instanceof MenuSeccionScreen
                || pantalla instanceof MenuCrafteoScreen;
    }
}
