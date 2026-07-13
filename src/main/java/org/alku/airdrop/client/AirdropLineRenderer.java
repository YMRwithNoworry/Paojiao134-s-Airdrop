package org.alku.airdrop.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.alku.airdrop.Airdrop;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = Airdrop.MODID, value = Dist.CLIENT)
public final class AirdropLineRenderer {
    private static final float RED = 1.0F;
    private static final float GREEN = 0.8F;
    private static final float BLUE = 0.0F;
    private static final float ALPHA = 0.9F;
    private static final double CROSSHAIR_OFFSET = 0.25D;

    private AirdropLineRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Vec3 target = AirdropTrackClientHandler.getTargetPos();
        if (target == null) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 cameraPos = camera.getPosition();
        Vec3 start = cameraPos.add(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot())
                .scale(CROSSHAIR_OFFSET));
        Vec3 end = target.add(0.0D, 1.0D, 0.0D);
        Vec3 normal = end.subtract(start).normalize();

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer consumer = minecraft.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        addVertex(consumer, matrix, start, normal);
        addVertex(consumer, matrix, end, normal);
        minecraft.renderBuffers().bufferSource().endBatch(RenderType.lines());
        poseStack.popPose();
    }

    private static void addVertex(VertexConsumer consumer, Matrix4f matrix, Vec3 position, Vec3 normal) {
        consumer.vertex(matrix, (float) position.x, (float) position.y, (float) position.z)
                .color(RED, GREEN, BLUE, ALPHA)
                .normal((float) normal.x, (float) normal.y, (float) normal.z)
                .endVertex();
    }
}
