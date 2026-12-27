package dev.anvilcraft.deerplus.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * 1.6.0 之前的 AnvilCraft 飘升机背包模型（64×32）。
 *
 * <p>1.6.0 更换了飘升机背包的模型与 UV，而秋枫飘升翼的贴图仍按旧版布局绘制，
 * 因此这里保留旧版几何。几何数据取自 AnvilCraft 旧版 {@code IonocraftBackpackModel}。</p>
 */
public class AutumniumIonocraftModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
        AnvilCraftDeerPlus.of("autumnium_ionocraft"), "main"
    );

    public AutumniumIonocraftModel(ModelPart root) {
        super(root);
    }

    @Override
    public void renderToBuffer(
        PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color
    ) {
        this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild(
            "body",
            CubeListBuilder.create()
                .texOffs(40, 0)
                .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.01F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        body.addOrReplaceChild(
            "capacitor_r1",
            CubeListBuilder.create()
                .texOffs(48, 24)
                .addBox(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 8.0F, 4.0F, 0.0F, 0.0F, -0.7854F)
        );

        PartDefinition rightArm = body.addOrReplaceChild(
            "right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 3.0F, 7.0F)
        );

        rightArm.addOrReplaceChild(
            "cube_r1",
            CubeListBuilder.create()
                .texOffs(0, 14)
                .addBox(-5.5F, -5.0F, 0.0F, 11.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1157F, -0.5675F, -3.1177F)
        );

        rightArm.addOrReplaceChild(
            "cube_r2",
            CubeListBuilder.create()
                .texOffs(0, 14)
                .addBox(-5.5F, -5.0F, 0.0F, 11.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0406F, -1.0028F, 0.072F)
        );

        rightArm.addOrReplaceChild(
            "cube_r3",
            CubeListBuilder.create()
                .texOffs(26, 21)
                .addBox(-13.0F, -1.0F, -4.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 21)
                .addBox(-11.0F, -1.0F, -4.0F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(22, 14)
                .addBox(-4.0F, -1.0F, 4.0F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0)
                .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0223F, -0.2177F, 0.0426F)
        );

        PartDefinition leftArm = body.addOrReplaceChild(
            "left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 3.0F, 7.0F)
        );

        leftArm.addOrReplaceChild(
            "cube_r4",
            CubeListBuilder.create()
                .texOffs(0, 21).mirror()
                .addBox(4.0F, -1.0F, -4.0F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(22, 14).mirror()
                .addBox(0.0F, -1.0F, 4.0F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 0).mirror()
                .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(26, 21).mirror()
                .addBox(11.0F, -1.0F, -4.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0223F, 0.2177F, -0.0426F)
        );

        leftArm.addOrReplaceChild(
            "cube_r5",
            CubeListBuilder.create()
                .texOffs(0, 14).mirror()
                .addBox(-5.5F, -5.0F, 0.0F, 11.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0406F, 1.0028F, -0.072F)
        );

        leftArm.addOrReplaceChild(
            "cube_r6",
            CubeListBuilder.create()
                .texOffs(0, 14).mirror()
                .addBox(-5.5F, -5.0F, 0.0F, 11.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1157F, 0.5675F, 3.1177F)
        );

        return LayerDefinition.create(meshdefinition, 64, 32);
    }
}
