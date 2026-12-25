package net.saullmc.pezntz.entity.client.vanilla;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ZombiesVanillaCliente {

    public static final boolean ZOMBIE = true;
    public static final boolean HUSK = true;

    @SubscribeEvent
    public static void registrar(EntityRenderersEvent.RegisterRenderers evento) {
        if (ZOMBIE) evento.registerEntityRenderer(EntityType.ZOMBIE, ZombieAnimadoRenderer::new);
        if (HUSK) evento.registerEntityRenderer(EntityType.HUSK, HuskAnimadoRenderer::new);
    }
}