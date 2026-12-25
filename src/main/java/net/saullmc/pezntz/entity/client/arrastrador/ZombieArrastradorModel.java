package net.saullmc.pezntz.entity.client.arrastrador;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.saullmc.pezntz.entity.animations.AnimacionUtil;
import net.saullmc.pezntz.entity.animations.ZombieArrastradorAnimationDefinitions;
import net.saullmc.pezntz.entity.custom.ZombieArrastrador;

public class ZombieArrastradorModel<T extends Entity> extends HierarchicalModel<T> {

    public static final float VELOCIDAD_PASO = 2.8F;
    public static final float ESCALA_PASO = 1.6F;

    private final ModelPart raiz;
    private final ModelPart bone;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart right_arm_1;
    private final ModelPart right_arm_2;
    private final ModelPart left_arm;
    private final ModelPart left_arm_1;
    private final ModelPart left_arm_2;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    public ZombieArrastradorModel(ModelPart root) {
        this.raiz = root;
        this.bone = root.getChild("bone");
        this.body = this.bone.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.right_arm_1 = this.right_arm.getChild("right_arm_1");
        this.right_arm_2 = this.right_arm_1.getChild("right_arm_2");
        this.left_arm = this.body.getChild("left_arm");
        this.left_arm_1 = this.left_arm.getChild("left_arm_1");
        this.left_arm_2 = this.left_arm_1.getChild("left_arm_2");
        this.right_leg = this.body.getChild("right_leg");
        this.left_leg = this.body.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 3.0F));

        PartDefinition body = bone.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, -2.0F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -2.0F, -12.0F, 8.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 11.0F, -0.1745F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, -1.0F));

        PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 0.3F, -0.0436F, 0.0F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-4.0F, -0.2F, 3.5F));

        PartDefinition right_arm_1 = right_arm.addOrReplaceChild("right_arm_1", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r3 = right_arm_1.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(32, 16).addBox(-2.0F, -3.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 0.7F, -2.5F, -1.156F, 0.5392F, 0.3911F));

        PartDefinition right_arm_2 = right_arm_1.addOrReplaceChild("right_arm_2", CubeListBuilder.create(), PartPose.offset(-3.5F, 1.2F, -5.0F));

        PartDefinition cube_r4 = right_arm_2.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(36, 27).addBox(-1.0F, -4.0F, -1.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 1.0F, -0.5F, 1.5708F, 0.0F, 0.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.0F, -0.2F, 3.5F));

        PartDefinition left_arm_1 = left_arm.addOrReplaceChild("left_arm_1", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r5 = left_arm_1.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(20, 32).addBox(-2.0F, -3.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 0.7F, -2.5F, -1.156F, -0.5392F, -0.3911F));

        PartDefinition left_arm_2 = left_arm_1.addOrReplaceChild("left_arm_2", CubeListBuilder.create(), PartPose.offset(3.5F, 1.2F, -5.0F));

        PartDefinition cube_r6 = left_arm_2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(36, 36).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 1.0F, -0.5F, 1.5708F, 0.0F, 0.0F));

        PartDefinition right_leg = body.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.0F, 1.0F, 11.0F));

        PartDefinition cube_r7 = right_leg.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 2.0F, 1.0F, 0.0349F, 0.0F, 0.0F));

        PartDefinition left_leg = body.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.0F, 1.0F, 11.0F));

        PartDefinition cube_r8 = left_leg.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.2618F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(netHeadYaw, headPitch);

        float paso = AnimacionUtil.pesoPaso(limbSwingAmount, ESCALA_PASO);
        AnimacionUtil.caminar(this, ZombieArrastradorAnimationDefinitions.walk, limbSwing, VELOCIDAD_PASO, paso);
        AnimacionUtil.continuo(this, ZombieArrastradorAnimationDefinitions.idle, ageInTicks, 1.0F - paso);

        if (entity instanceof ZombieArrastrador mob) {
            this.animate(mob.attackAnimationState, ZombieArrastradorAnimationDefinitions.attack, ageInTicks, 1.0F);
        }
    }

    private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -30.0F, 30.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -30.0F, 5.0F);

        this.head.yRot = pNetHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = pHeadPitch * ((float) Math.PI / 180F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.raiz.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.raiz;
    }
}