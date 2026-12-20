package com.melsh.mod.client;

import com.melsh.mod.MelshMod;
import com.melsh.mod.entity.MelshEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MelshModel<T extends MelshEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(MelshMod.MODID, "melsh"), "main");

    private final ModelPart root;
    private final ModelPart body3;
    private final ModelPart body2;
    private final ModelPart body1;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart right_leg1;
    private final ModelPart right_leg2;
    private final ModelPart left_leg1;
    private final ModelPart left_leg2;
    private final ModelPart right_arm1;
    private final ModelPart right_arm2;
    private final ModelPart left_arm1;
    private final ModelPart left_arm2;

    public MelshModel(ModelPart root) {
        this.root = root;
        this.body3 = root.getChild("body3");
        this.body2 = this.body3.getChild("body2");
        this.body1 = this.body2.getChild("body1");
        this.neck = this.body1.getChild("neck");
        this.head = this.neck.getChild("head");
        this.right_leg1 = this.body3.getChild("right_leg1");
        this.right_leg2 = this.right_leg1.getChild("right_leg2");
        this.left_leg1 = this.body3.getChild("left_leg1");
        this.left_leg2 = this.left_leg1.getChild("left_leg2");
        this.right_arm1 = this.body1.getChild("right_arm1");
        this.right_arm2 = this.right_arm1.getChild("right_arm2");
        this.left_arm1 = this.body1.getChild("left_arm1");
        this.left_arm2 = this.left_arm1.getChild("left_arm2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body3 = partdefinition.addOrReplaceChild("body3", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-4.0F, -2.0F, -3.0F, 9.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, -17.0F, 3.0F));

        PartDefinition body2 = body3.addOrReplaceChild("body2", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.0F, -10.0F, -1.0F, 3.0F, 11.0F, 2.0F),
                PartPose.offset(1.0F, -2.0F, 0.0F));

        PartDefinition body1 = body2.addOrReplaceChild("body1", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-4.0F, -10.0F, -3.0F, 7.0F, 10.0F, 5.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));

        PartDefinition neck = body1.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(38, 10).addBox(-1.0F, -2.5F, -0.3F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -12.0F, 0.0F, -0.3054F, 0.0F, 0.0F));

        neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -7.0F, -2.0F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, -3.0F));

        PartDefinition right_arm1 = body1.addOrReplaceChild("right_arm1", CubeListBuilder.create()
                .texOffs(48, 22).addBox(0.0F, 0.0F, -2.0F, 2.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(3.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        right_arm1.addOrReplaceChild("right_arm2", CubeListBuilder.create()
                .texOffs(24, 46).addBox(0.0F, -2.0F, -2.0F, 3.0F, 14.0F, 3.0F)
                .texOffs(0, 53).addBox(2.0F, 11.0F, -2.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(4, 53).addBox(1.0F, 11.0F, -2.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(8, 53).addBox(0.0F, 11.0F, -2.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(12, 53).addBox(-1.0F, 10.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition left_arm1 = body1.addOrReplaceChild("left_arm1", CubeListBuilder.create()
                .texOffs(48, 39).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 14.0F, 3.0F),
                PartPose.offsetAndRotation(-3.0F, -10.0F, -1.0F, 0.0F, 0.0F, -0.1745F));

        left_arm1.addOrReplaceChild("left_arm2", CubeListBuilder.create()
                .texOffs(36, 46).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 14.0F, 3.0F)
                .texOffs(16, 53).addBox(1.0F, 11.0F, 0.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(20, 53).addBox(0.0F, 11.0F, 0.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(48, 56).addBox(-1.0F, 11.0F, 0.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(52, 56).addBox(-2.0F, 10.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition right_leg1 = body3.addOrReplaceChild("right_leg1", CubeListBuilder.create()
                .texOffs(24, 22).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 21.0F, 3.0F),
                PartPose.offset(3.0F, 2.0F, 0.0F));

        right_leg1.addOrReplaceChild("right_leg2", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-1.0F, -1.0F, -1.0F, 3.0F, 21.0F, 3.0F)
                .texOffs(38, 0).addBox(1.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F)
                .texOffs(38, 5).addBox(0.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F)
                .texOffs(48, 0).addBox(-1.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offset(-1.0F, 20.0F, -1.0F));

        PartDefinition left_leg1 = body3.addOrReplaceChild("left_leg1", CubeListBuilder.create()
                .texOffs(12, 29).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 21.0F, 3.0F),
                PartPose.offset(-1.0F, 2.0F, 0.0F));

        left_leg1.addOrReplaceChild("left_leg2", CubeListBuilder.create()
                .texOffs(36, 22).addBox(-1.0F, -1.0F, -1.0F, 3.0F, 21.0F, 3.0F)
                .texOffs(48, 5).addBox(1.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F)
                .texOffs(52, 10).addBox(0.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F)
                .texOffs(52, 15).addBox(-1.0F, 19.0F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offset(-1.0F, 20.0F, -1.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.body3.setPos(0.0F, -17.0F, 3.0F);
        this.body3.setRotation(0.0F, 0.0F, 0.0F);
        this.body2.setRotation(0.0F, 0.0F, 0.0F);
        this.body1.setRotation(0.0F, 0.0F, 0.0F);
        this.neck.setRotation(-0.3054F, 0.0F, 0.0F);
        this.head.setRotation(headPitch * ((float) Math.PI / 180F), netHeadYaw * ((float) Math.PI / 180F), 0.0F);

        int sleepMode = entity.getSleepMode(); // 0 = не спит, 1 = калачиком на кровати, 2 = вытянувшись на ковре
        int ceilingHeight = entity.getCeilingClearance(); // 1, 2, 3 или 4 блока

        if (sleepMode == 1) {
            // Сон калачиком на кровати
            this.body3.setPos(0.0F, 18.0F, 0.0F);
            this.body3.zRot = (float) Math.PI / 2F;
            this.body2.xRot = 0.65F;
            this.body1.xRot = 0.65F;
            this.neck.xRot = 0.45F;
            this.right_leg1.xRot = -1.6F;
            this.right_leg2.xRot = 2.1F;
            this.left_leg1.xRot = -1.5F;
            this.left_leg2.xRot = 2.0F;
            this.right_arm1.xRot = -1.1F;
            this.right_arm2.xRot = -1.4F;
            this.left_arm1.xRot = -1.0F;
            this.left_arm2.xRot = -1.3F;
            return;
        } else if (sleepMode == 2) {
            // Сон вытянувшись во весь рост на ковре
            this.body3.setPos(0.0F, 21.0F, 0.0F);
            this.body3.xRot = (float) Math.PI / 2F;
            this.right_leg1.xRot = 0.0F;
            this.right_leg2.xRot = 0.0F;
            this.left_leg1.xRot = 0.0F;
            this.left_leg2.xRot = 0.0F;
            this.right_arm1.xRot = -0.2F;
            this.right_arm2.xRot = 0.0F;
            this.left_arm1.xRot = -0.2F;
            this.left_arm2.xRot = 0.0F;
            return;
        }

        // Базовая ходьба ногами и руками
        float walkLeg = Mth.cos(limbSwing * 0.55F) * 0.75F * limbSwingAmount;
        this.right_leg1.xRot = walkLeg;
        this.left_leg1.xRot = -walkLeg;
        this.right_leg2.xRot = Math.max(0.0F, -walkLeg * 0.6F);
        this.left_leg2.xRot = Math.max(0.0F, walkLeg * 0.6F);

        this.right_arm1.xRot = -walkLeg * 0.6F;
        this.left_arm1.xRot = walkLeg * 0.6F;
        this.right_arm2.xRot = -0.25F;
        this.left_arm2.xRot = -0.25F;

        // Адаптация под высоту потолка (1, 2 или 3 блока)
        if (ceilingHeight == 1) {
            // Ползёт на животе/четвереньках в 1 блок
            this.body3.setPos(0.0F, 14.0F, 0.0F);
            this.body3.xRot = 1.45F;
            this.body2.xRot = 0.1F;
            this.body1.xRot = -0.15F;
            this.neck.xRot = -1.2F;
            this.right_arm1.xRot = -1.4F + walkLeg;
            this.left_arm1.xRot = -1.4F - walkLeg;
            this.right_leg1.xRot = -0.3F - walkLeg;
            this.left_leg1.xRot = -0.3F + walkLeg;
        } else if (ceilingHeight == 2) {
            // Сильно приседает под потолок в 2 блока
            this.body3.setPos(0.0F, 3.0F, 3.0F);
            this.body2.xRot = 0.55F;
            this.body1.xRot = 0.55F;
            this.neck.xRot = -0.9F;
            this.right_leg1.xRot = -0.85F + walkLeg;
            this.right_leg2.xRot = 1.55F;
            this.left_leg1.xRot = -0.85F - walkLeg;
            this.left_leg2.xRot = 1.55F;
            this.right_arm1.xRot = -0.9F - walkLeg;
            this.left_arm1.xRot = -0.9F + walkLeg;
        } else if (ceilingHeight == 3) {
            // Слегка сутулится под 3 блока
            this.body3.setPos(0.0F, -11.0F, 3.0F);
            this.body2.xRot = 0.35F;
            this.body1.xRot = 0.35F;
            this.neck.xRot = -0.65F;
            this.right_leg1.xRot = -0.35F + walkLeg;
            this.right_leg2.xRot = 0.7F;
            this.left_leg1.xRot = -0.35F - walkLeg;
            this.left_leg2.xRot = 0.7F;
        }

        // Если смотрит в окно с крыши — свешивает шею и голову вниз
        if (entity.isPeekingWindow()) {
            this.body2.xRot = 0.45F;
            this.body1.xRot = 0.55F;
            this.neck.xRot = 0.75F;
        }

        // Взмах когтями при атаке
        if (this.attackTime > 0.0F) {
            float swing = Mth.sin(this.attackTime * (float) Math.PI);
            this.right_arm1.xRot = -2.1F * swing;
            this.left_arm1.xRot = -2.1F * swing;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        body3.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
