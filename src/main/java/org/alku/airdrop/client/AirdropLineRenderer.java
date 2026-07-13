package org.alku.airdrop.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.alku.airdrop.Airdrop;

@Mod.EventBusSubscriber(modid = Airdrop.MODID, value = Dist.CLIENT)
public final class AirdropLineRenderer {
    private static final float RED = 1.0F;
    private static final float GREEN = 0.8F;
    private static final float BLUE = 0.0F;
    private static final float ALPHA = 0.9F;
    private static final double CROSSHAIR_OFFSET = 0.15D;
    private static final float LINE_WIDTH = 2.5F;

    private AirdropLineRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Vec3 target = AirdropTrackClientHandler.getTargetPos();
        if (target == null) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 cameraPos = camera.getPosition();
        Vec3 start = cameraPos.add(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot())
                .scale(CROSSHAIR_OFFSET));
        Vec3 end = target.add(0.0D, 1.0D, 0.0D);
        Vec3 relativeStart = start.subtract(cameraPos);
        Vec3 relativeEnd = end.subtract(cameraPos);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        renderLine(poseStack, relativeStart, relativeEnd);
        poseStack.popPose();
    }

    private static void renderLine(PoseStack poseStack, Vec3 start, Vec3 end) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.lineWidth(LINE_WIDTH);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        builder.vertex(poseStack.last().pose(), (float) start.x, (float) start.y, (float) start.z)
                .color(RED, GREEN, BLUE, ALPHA)
                .endVertex();
        builder.vertex(poseStack.last().pose(), (float) end.x, (float) end.y, (float) end.z)
                .color(RED, GREEN, BLUE, ALPHA)
                .endVertex();
        BufferUploader.drawWithShader(builder.end());

        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        AirdropTrackClientHandler.clearTarget();
    }
}
