package net.saullmc.pezntz.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RadiacionEffect extends MobEffect {

    private static final int INTERVALO_BASE = 40;

    private static final float DANIO = 1.0F;

    public static final boolean LA_LECHE_NO_LA_QUITA = true;

    public RadiacionEffect() {
        super(MobEffectCategory.HARMFUL, 0x7ACB4A);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        if (duration < 0) return true;
        int intervalo = intervalo(amplifier);
        return intervalo <= 0 || duration % intervalo == 0;
    }

    private static int intervalo(int amplifier) {
        return INTERVALO_BASE >> Math.min(amplifier, 5);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return LA_LECHE_NO_LA_QUITA ? new ArrayList<>() : super.getCurativeItems();
    }

    private static boolean haciendoDanio = false;

    public static boolean estaHaciendoDanio() {
        return haciendoDanio;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return;

        MobEffectInstance instancia = entity.getEffect(this);
        if (instancia != null && instancia.isInfiniteDuration()) {
            int intervalo = intervalo(amplifier);
            if (intervalo > 0 && entity.tickCount % intervalo != 0) return;
        }

        haciendoDanio = true;
        try {
            entity.hurt(entity.damageSources().magic(), DANIO);
        } finally {
            haciendoDanio = false;
        }
    }
}