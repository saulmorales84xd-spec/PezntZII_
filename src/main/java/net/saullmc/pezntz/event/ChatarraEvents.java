package net.saullmc.pezntz.event;

import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.entity.custom.VehiculoBase;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class ChatarraEvents {

    public static final boolean LA_POCION_DE_AGUA_LO_APAGA = true;

    public static final double RADIO_POCION_DE_AGUA = 4.0D;

    @SubscribeEvent
    public static void alImpactar(ProjectileImpactEvent evento) {
        if (!LA_POCION_DE_AGUA_LO_APAGA) return;
        if (!(evento.getProjectile() instanceof ThrownPotion pocion)) return;
        if (pocion.level().isClientSide()) return;

        ItemStack stack = pocion.getItem();
        if (PotionUtils.getPotion(stack) != Potions.WATER || !PotionUtils.getMobEffects(stack).isEmpty()) return;

        AABB zona = pocion.getBoundingBox().inflate(RADIO_POCION_DE_AGUA, 2.0D, RADIO_POCION_DE_AGUA);
        double limite = RADIO_POCION_DE_AGUA * RADIO_POCION_DE_AGUA;

        for (VehiculoBase vehiculo : pocion.level().getEntitiesOfClass(VehiculoBase.class, zona, VehiculoBase::estaArdiendo)) {
            if (vehiculo.distanceToSqr(pocion) <= limite) {
                vehiculo.apagar();
            }
        }
    }
}