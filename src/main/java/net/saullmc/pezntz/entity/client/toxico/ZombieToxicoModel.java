package net.saullmc.pezntz.entity.client.toxico;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.saullmc.pezntz.entity.animations.AnimacionUtil;
import net.saullmc.pezntz.entity.animations.ZombieToxicoAnimationDefinitions;
import net.saullmc.pezntz.entity.custom.ZombieToxico;

public class ZombieToxicoModel<T extends Entity> extends HierarchicalModel<T> {

    public static final float VELOCIDAD_PASO = 7.3F;
    public static final float ESCALA_PASO = 2.2F;

    private final ModelPart raiz;
    private final ModelPart bone;
    private final ModelPart body;
    private final ModelPart body_2;
    private final ModelPart body_1;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart right_arm_1;
    private final ModelPart right_arm_2;
    private final ModelPart left_arm;
    private final ModelPart left_arm_1;
    private final ModelPart left_arm_2;
    private final ModelPart right_leg;
    private final ModelPart right_leg_1;
    private final ModelPart right_leg_2;
    private final ModelPart left_leg;
    private final ModelPart left_leg_1;
    private final ModelPart left_leg_2;

    public ZombieToxicoModel(ModelPart root) {
        this.raiz = root;
        this.bone = root.getChild("bone");
        this.body = this.bone.getChild("body");
        this.body_2 = this.body.getChild("body_2");
        this.body_1 = this.body.getChild("body_1");
        this.head = this.body_1.getChild("head");
        this.right_arm = this.body_1.getChild("right_arm");
        this.right_arm_1 = this.right_arm.getChild("right_arm_1");
        this.right_arm_2 = this.right_arm_1.getChild("right_arm_2");
        this.left_arm = this.body_1.getChild("left_arm");
        this.left_arm_1 = this.left_arm.getChild("left_arm_1");
        this.left_arm_2 = this.left_arm_1.getChild("left_arm_2");
        this.right_leg = this.bone.getChild("right_leg");
        this.right_leg_1 = this.right_leg.getChild("right_leg_1");
        this.right_leg_2 = this.right_leg_1.getChild("right_leg_2");
        this.left_leg = this.bone.getChild("left_leg");
        this.left_leg_1 = this.left_leg.getChild("left_leg_1");
        this.left_leg_2 = this.left_leg_1.getChild("left_leg_2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = bone.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.3F, -13.0F, 0.4F));

        PartDefinition body_2 = body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(40, 16).addBox(-1.4599F, -1.271F, -1.5138F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body_1 = body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(0, 16).addBox(-3.9904F, -10.2679F, -1.9774F, 8.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, -2.0F, 0.4F));

        PartDefinition head = body_1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0051F, -7.2732F, -4.0182F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.7F, -9.5F, -0.6F));

        PartDefinition right_arm = body_1.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-6.5F, -7.5F, -1.3F));

        PartDefinition right_arm_1 = right_arm.addOrReplaceChild("right_arm_1", CubeListBuilder.create().texOffs(32, 8).addBox(-1.9903F, -0.4385F, -2.0313F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_arm_2 = right_arm_1.addOrReplaceChild("right_arm_2", CubeListBuilder.create().texOffs(0, 39).addBox(-1.5224F, -0.7232F, -1.4986F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, 3.3F, 0.7F));

        PartDefinition left_arm = body_1.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.7F, -7.5F, -1.0F));

        PartDefinition left_arm_1 = left_arm.addOrReplaceChild("left_arm_1", CubeListBuilder.create().texOffs(24, 27).addBox(-2.0142F, -0.6402F, -1.981F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_arm_2 = left_arm_1.addOrReplaceChild("left_arm_2", CubeListBuilder.create().texOffs(28, 37).addBox(-1.51F, -0.7211F, -1.4886F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.7F, 5.0F, 0.9F));

        PartDefinition right_leg = bone.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.0F, -12.0F, 0.25F));

        PartDefinition right_leg_1 = right_leg.addOrReplaceChild("right_leg_1", CubeListBuilder.create().texOffs(24, 16).addBox(-2.0F, -0.0198F, -1.9976F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_leg_2 = right_leg_1.addOrReplaceChild("right_leg_2", CubeListBuilder.create().texOffs(0, 30).addBox(-2.0F, -0.0365F, -2.2168F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, -0.45F));

        PartDefinition left_leg = bone.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.0F, -12.0F, 0.0F));

        PartDefinition left_leg_1 = left_leg.addOrReplaceChild("left_leg_1", CubeListBuilder.create().texOffs(32, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_leg_2 = left_leg_1.addOrReplaceChild("left_leg_2", CubeListBuilder.create().texOffs(16, 37).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.1F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(netHeadYaw, headPitch);

        float paso = AnimacionUtil.pesoPaso(limbSwingAmount, ESCALA_PASO);
        AnimacionUtil.caminar(this, ZombieToxicoAnimationDefinitions.walk, limbSwing, VELOCIDAD_PASO, paso);
        AnimacionUtil.continuo(this, ZombieToxicoAnimationDefinitions.idle, ageInTicks, 1.0F - paso);

        if (entity instanceof ZombieToxico mob) {
            this.animate(mob.attackAnimationState, ZombieToxicoAnimationDefinitions.attack, ageInTicks, 1.0F);
        }
    }

    private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -35.0F, 35.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -25.0F, 40.0F);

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