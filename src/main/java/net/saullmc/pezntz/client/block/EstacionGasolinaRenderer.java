package net.saullmc.pezntz.client.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import net.saullmc.pezntz.block.entity.EstacionGasolinaEntity;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class EstacionGasolinaRenderer extends GeoBlockRenderer<EstacionGasolinaEntity> {

    public static final float CONTADOR_X = 0.5F;
    public static final float CONTADOR_Y = 3.45F;
    public static final float CONTADOR_Z = 0.5F;

    public static final float CONTADOR_ESCALA = 0.025F;

    public static final int CONTADOR_COLOR = 0xFFFFFF;

    public static final boolean CONTADOR_SOMBRA = false;

    public static final boolean CONTADOR_FONDO = false;

    public static final boolean CONTADOR_ATRAVIESA_BLOQUES = false;

    public static final double CONTADOR_DISTANCIA_MAXIMA = 24.0D;

    public EstacionGasolinaRenderer(BlockEntityRendererProvider.Context context) {
        super(new EstacionGasolinaModel());
    }

    @Override
    public void renderFinal(PoseStack poseStack, EstacionGasolinaEntity be, BakedGeoModel model,
                            MultiBufferSource bufferSource, VertexConsumer buffer,
                            float partialTick, int packedLight, int packedOverlay,
                            float red, float green, float blue, float alpha) {

        super.renderFinal(poseStack, be, model, bufferSource, buffer, partialTick,
                packedLight, packedOverlay, red, green, blue, alpha);

        renderContador(be, poseStack, bufferSource);
    }

    private void renderContador(EstacionGasolinaEntity be, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (!be.estaRecargando()) return;

        Minecraft mc = Minecraft.getInstance();
        Camera camara = mc.gameRenderer.getMainCamera();

        Vec3 centro = Vec3.atCenterOf(be.getBlockPos());
        double limite = CONTADOR_DISTANCIA_MAXIMA * CONTADOR_DISTANCIA_MAXIMA;
        if (camara.getPosition().distanceToSqr(centro) > limite) return;

        String texto = tiempo(be.getTicksRestantes());

        poseStack.pushPose();
        poseStack.translate(CONTADOR_X, CONTADOR_Y, CONTADOR_Z);
        poseStack.mulPose(camara.rotation());
        poseStack.scale(-CONTADOR_ESCALA, -CONTADOR_ESCALA, CONTADOR_ESCALA);

        Font font = mc.font;
        float x = -font.width(texto) / 2.0F;
        int color = 0xFF000000 | CONTADOR_COLOR;
        int fondo = CONTADOR_FONDO ? (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24 : 0;

        Matrix4f matriz = poseStack.last().pose();

        font.drawInBatch(texto, x, 0.0F, color, CONTADOR_SOMBRA, matriz, bufferSource,
                CONTADOR_ATRAVIESA_BLOQUES ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
                fondo, 15728880);

        poseStack.popPose();
    }

    private static String tiempo(int ticks) {
        int segundos = (ticks + 19) / 20;
        int horas = segundos / 3600;
        int minutos = (segundos % 3600) / 60;
        int resto = segundos % 60;

        return horas > 0
                ? String.format("%d:%02d:%02d", horas, minutos, resto)
                : String.format("%d:%02d", minutos, resto);
    }
}