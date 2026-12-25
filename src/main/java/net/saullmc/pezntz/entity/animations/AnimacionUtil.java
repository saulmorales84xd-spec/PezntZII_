package net.saullmc.pezntz.entity.animations;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public final class AnimacionUtil {

    private static final Vector3f CACHE = new Vector3f();

    private AnimacionUtil() {
    }

    public static float pesoPaso(float limbSwingAmount, float escala) {
        return Mth.clamp(limbSwingAmount * escala, 0.0F, 1.0F);
    }

    public static void caminar(HierarchicalModel<?> modelo, AnimationDefinition animacion, float limbSwing, float velocidad, float peso) {
        if (peso <= 0.001F) return;
        long ms = (long) (limbSwing * 50.0F * velocidad);
        KeyframeAnimations.animate(modelo, animacion, ms, peso, CACHE);
    }

    public static void continuo(HierarchicalModel<?> modelo, AnimationDefinition animacion, float ageInTicks, float peso) {
        if (peso <= 0.001F) return;
        long ms = (long) (ageInTicks * 50.0F);
        KeyframeAnimations.animate(modelo, animacion, ms, peso, CACHE);
    }
}