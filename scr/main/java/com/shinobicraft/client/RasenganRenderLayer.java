package com.shinobicraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinobicraft.capability.ShinobiDataProvider;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RasenganRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    // ใช้ Texture ลำแสง Beacon ของตัวเกมเอง ทำให้เรืองแสงและหมุนวนสวยทันทีโดยไม่ต้องสร้างไฟล์ PNG
    private static final ResourceLocation SWIRL_TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");

    public RasenganRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {

        boolean isHolding = player.getCapability(ShinobiDataProvider.SHINOBI_DATA)
                .map(data -> "rasengan".equals(data.getActiveHeldJutsu()))
                .orElse(false);

        if (!isHolding) return;

        poseStack.pushPose();
        this.getParentModel().rightArm.translateAndRotate(poseStack);
        poseStack.translate(-0.0625F, 0.65F, -0.15F);

        float spinAngle = (player.tickCount + partialTicks) * 40.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));
        poseStack.mulPose(Axis.XP.rotationDegrees(spinAngle * 0.8F));

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.eyes(SWIRL_TEXTURE));

        renderGlowingSphere(poseStack, vertexConsumer, 0.35F, 0.1F, 0.65F, 1.0F, 0.85F);
        renderGlowingSphere(poseStack, vertexConsumer, 0.20F, 0.8F, 0.95F, 1.0F, 1.0F);

        poseStack.popPose();
    }

    private void renderGlowingSphere(PoseStack poseStack, VertexConsumer consumer, float radius, float r, float g, float b, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f m4 = pose.pose();
        Matrix3f m3 = pose.normal();

        int stacks = 12;
        int slices = 12;

        for (int i = 0; i < stacks; ++i) {
            float phi1 = (float) (Math.PI * i / stacks);
            float phi2 = (float) (Math.PI * (i + 1) / stacks);

            for (int j = 0; j < slices; ++j) {
                float theta1 = (float) (2.0 * Math.PI * j / slices);
                float theta2 = (float) (2.0 * Math.PI * (j + 1) / slices);

                addVertex(consumer, m4, m3, radius, phi1, theta1, r, g, b, alpha, 0, 0);
                addVertex(consumer, m4, m3, radius, phi2, theta1, r, g, b, alpha, 0, 1);
                addVertex(consumer, m4, m3, radius, phi2, theta2, r, g, b, alpha, 1, 1);
                addVertex(consumer, m4, m3, radius, phi1, theta2, r, g, b, alpha, 1, 0);
            }
        }
    }

    private void addVertex(VertexConsumer consumer, Matrix4f m4, Matrix3f m3, float radius, float phi, float theta,
                           float r, float g, float b, float a, float u, float v) {
        float x = (float) (radius * Math.sin(phi) * Math.cos(theta));
        float y = (float) (radius * Math.cos(phi));
        float z = (float) (radius * Math.sin(phi) * Math.sin(theta));

        consumer.vertex(m4, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(m3, x, y, z)
                .endVertex();
    }
}