package net.saullmc.pezntz.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.saullmc.pezntz.PezntZMod;

public class OjosBrillantesLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    public static final boolean OJOS_BRILLAN = true;

    public static final float INTENSIDAD = 1.0F;

    public static final boolean OCULTAR_SI_ES_INVISIBLE = true;

    private final RenderType tipo;

    public OjosBrillantesLayer(RenderLayerParent<T, M> padre, ResourceLocation textura) {
        super(padre);
        this.tipo = RenderType.eyes(textura);
    }

    public static ResourceLocation textura(String ruta) {
        return new ResourceLocation(PezntZMod.MOD_ID, "textures/entity/" + ruta);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, T entidad, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!OJOS_BRILLAN) return;
        if (OCULTAR_SI_ES_INVISIBLE && entidad.isInvisible()) return;

        float brillo = Mth.clamp(INTENSIDAD, 0.0F, 1.0F);
        if (brillo <= 0.0F) return;

        VertexConsumer consumidor = buffers.getBuffer(this.tipo);
        this.getParentModel().renderToBuffer(pose, consumidor, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                brillo, brillo, brillo, 1.0F);
    }
}