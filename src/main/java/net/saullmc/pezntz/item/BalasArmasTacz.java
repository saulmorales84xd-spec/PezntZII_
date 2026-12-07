package net.saullmc.pezntz.item;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class BalasArmasTacz {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final boolean ACTIVO = true;

    public static final String CARPETA = "datapacks/pezntz_armas";

    public static final String ID = "tacz_resources_pezntz";

    public static final int FORMATO_DATOS = 15;

    @SubscribeEvent
    public static void alBuscarPaquetes(AddPackFindersEvent evento) {
        if (!ACTIVO) return;
        if (evento.getPackType() != PackType.SERVER_DATA) return;

        Path ruta = ModList.get().getModFileById(PezntZMod.MOD_ID).getFile().findResource(CARPETA);
        if (ruta == null || !Files.exists(ruta)) {
            LOGGER.error("PezntZ: no se encontro la carpeta {} dentro del mod, las armas usan sus balas normales", CARPETA);
            return;
        }

        Component nombre = Component.literal("PezntZ - Balas de armas");
        Pack.Info info = new Pack.Info(nombre, FORMATO_DATOS, FeatureFlagSet.of());

        Pack paquete = Pack.create(ID, nombre, true,
                id -> new PathPackResources(id, ruta, true),
                info, PackType.SERVER_DATA, Pack.Position.TOP, false, PackSource.BUILT_IN);

        evento.addRepositorySource(consumidor -> consumidor.accept(paquete));
        LOGGER.info("PezntZ: paquete de balas de armas registrado ({})", ID);
    }
}