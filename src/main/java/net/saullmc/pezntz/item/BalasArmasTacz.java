package net.saullmc.pezntz.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class BalasArmasTacz {

    public static final boolean ACTIVO = true;

    public static final String CARPETA = "datapacks/pezntz_armas";

    public static final String ID = "tacz_resources_pezntz";

    @SubscribeEvent
    public static void alBuscarPaquetes(AddPackFindersEvent evento) {
        if (!ACTIVO) return;
        if (evento.getPackType() != PackType.SERVER_DATA) return;

        Path ruta = ModList.get().getModFileById(PezntZMod.MOD_ID).getFile().findResource(CARPETA);
        if (ruta == null || !Files.exists(ruta)) return;

        Pack paquete = Pack.readMetaAndCreate(ID, Component.literal("PezntZ - Balas de armas"), true,
                id -> new PathPackResources(id, ruta, true),
                PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);

        if (paquete != null) evento.addRepositorySource(consumidor -> consumidor.accept(paquete));
    }
}