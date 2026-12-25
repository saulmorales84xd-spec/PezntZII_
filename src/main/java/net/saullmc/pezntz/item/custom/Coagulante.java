package net.saullmc.pezntz.item.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.saullmc.pezntz.effect.ModEffects;

import java.util.ArrayList;
import java.util.List;

public class Coagulante extends JeringaItem {

    public Coagulante(Properties properties) {
        super(properties, "coagulante");
    }

    @Override
    protected void aplicar(ServerPlayer usuario, Player receptor) {

        List<MobEffect> aQuitar = new ArrayList<>();

        for (MobEffectInstance instancia : receptor.getActiveEffects()) {
            MobEffect efecto = instancia.getEffect();
            if (efecto == ModEffects.RADIACION.get() || efecto == ModEffects.Infeccion.get()) continue;
            if (efecto.getCategory() == MobEffectCategory.HARMFUL) {
                aQuitar.add(efecto);
            }
        }

        for (MobEffect efecto : aQuitar) {
            receptor.removeEffect(efecto);
        }
    }
}