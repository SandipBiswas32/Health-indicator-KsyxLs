package me.andrew.ksyxls.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.andrew.ksyxls.Config;
import me.andrew.ksyxls.HealthState;
import me.andrew.ksyxls.HeartType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL")
    )
    private void ksyxls$render(LivingEntityRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState camera, CallbackInfo ci) {
        if (!Config.getRenderingEnabled()) return;
        if (!(state instanceof AvatarRenderState playerState)) return;

        HealthState health = (HealthState) playerState;
        if (!health.ksyxls$show()) return;

        matrices.pushPose();

        matrices.translate(0.0, state.boundingBoxHeight + 0.5, 0.0);
        if (state.nameTag != null) {
            matrices.translate(0.0, 9.0 * 1.15 * 0.025, 0.0);
            if (playerState.scoreText != null) {
                matrices.translate(0.0, 9.0 * 1.15 * 0.025, 0.0);
            }
        }

        matrices.mulPose(camera.orientation);
        matrices.scale(-1.0F, 1.0F, 1.0F);
        matrices.scale(0.025F, 0.025F, 0.025F);
        matrices.translate(0.0F, Config.getHeartOffset(), 0.0F);

        int healthRed = Mth.ceil(health.ksyxls$health());
        int maxHealth = Mth.ceil(health.ksyxls$maxHealth());
        int healthYellow = Mth.ceil(health.ksyxls$absorption());

        int heartsRed = Mth.ceil(healthRed / 2.0f);
        boolean lastRedHalf = (healthRed & 1) == 1;
        int heartsNormal = Mth.ceil(maxHealth / 2.0f);
        int heartsYellow = Mth.ceil(healthYellow / 2.0f);
        boolean lastYellowHalf = (healthYellow & 1) == 1;
        int heartsTotal = heartsNormal + heartsYellow;

        int heartsPerRow = Config.getHeartStackingEnabled() ? 10 : Math.max(heartsTotal, 1);
        int rowsTotal = (heartsTotal + heartsPerRow - 1) / heartsPerRow;
        int rowOffset = Math.max(10 - (rowsTotal - 2), 3);

        float maxX = (Math.min(heartsTotal, heartsPerRow) * 8 + 1) / 2.0f;
        for (int heart = 0; heart < heartsTotal; heart++) {
            float x = maxX - (heart % heartsPerRow) * 8;
            int row = heart / heartsPerRow;
            float y = row * rowOffset;
            float z = row * 0.1F;
            ksyxls$drawHeart(matrices, queue, x, y, z, HeartType.EMPTY);

            HeartType type = null;
            if (heart < heartsRed) {
                type = heart == heartsRed - 1 && lastRedHalf ? HeartType.RED_HALF : HeartType.RED_FULL;
            } else if (heart >= heartsNormal) {
                type = heart == heartsTotal - 1 && lastYellowHalf ? HeartType.YELLOW_HALF : HeartType.YELLOW_FULL;
            }
            if (type != null) {
                // Slightly in front of the empty container to avoid flickering
                ksyxls$drawHeart(matrices, queue, x, y, z + 0.05F, type);
            }
        }

        matrices.popPose();
    }

    @Unique
    private static void ksyxls$drawHeart(PoseStack matrices, SubmitNodeCollector queue, float x, float y, float z, HeartType type) {
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
        TextureAtlasSprite sprite = atlas.getSprite(type.texture);
        float size = 9.0F;

        queue.submitCustomGeometry(matrices, RenderTypes.text(sprite.atlasLocation()), (pose, buffer) -> {
            ksyxls$vertex(pose, buffer, x, y - size, z, sprite.getU0(), sprite.getV1());
            ksyxls$vertex(pose, buffer, x - size, y - size, z, sprite.getU1(), sprite.getV1());
            ksyxls$vertex(pose, buffer, x - size, y, z, sprite.getU1(), sprite.getV0());
            ksyxls$vertex(pose, buffer, x, y, z, sprite.getU0(), sprite.getV0());
        });
    }

    @Unique
    private static void ksyxls$vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setLight(0xF000F0);
    }
}
