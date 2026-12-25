package net.saullmc.pezntz.entity.client.vanilla;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.saullmc.pezntz.entity.client.OjosBrillantesLayer;

public class HuskAnimadoRenderer extends ZombieAnimadoRenderer {

    private static final ResourceLocation TEXTURA = new ResourceLocation("textures/entity/zombie/husk.png");

    public static final ResourceLocation OJOS = OjosBrillantesLayer.textura("zombievanilla/husk_ojos.png");

    public HuskAnimadoRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, ModelLayers.HUSK, ModelLayers.HUSK_INNER_ARMOR, ModelLayers.HUSK_OUTER_ARMOR, OJOS);
    }

    @Override
    protected void scale(Zombie zombie, PoseStack pose, float partialTick) {
        pose.scale(1.0625F, 1.0625F, 1.0625F);
        super.scale(zombie, pose, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie zombie) {
        return TEXTURA;
    }
}