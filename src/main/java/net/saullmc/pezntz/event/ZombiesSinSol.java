package net.saullmc.pezntz.event;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class ZombiesSinSol {

    public static final boolean ZOMBIES_SE_QUEMAN_CON_EL_SOL = false;

    public static final boolean INCLUIR_AHOGADOS = true;

    @SubscribeEvent
    public static void alActualizar(LivingEvent.LivingTickEvent evento) {
        if (ZOMBIES_SE_QUEMAN_CON_EL_SOL) return;

        LivingEntity entidad = evento.getEntity();
        if (entidad.level().isClientSide()) return;

        EntityType<?> tipo = entidad.getType();
        boolean vanilla = tipo == EntityType.ZOMBIE || tipo == EntityType.ZOMBIE_VILLAGER
                || (INCLUIR_AHOGADOS && tipo == EntityType.DROWNED);

        if (vanilla) {
            entidad.setIsInPowderSnow(true);
        }
    }
}