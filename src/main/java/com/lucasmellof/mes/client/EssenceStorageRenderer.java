package com.lucasmellof.mes.client;

import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.block.EssenceStorageBlock;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class EssenceStorageRenderer implements BlockEntityRenderer<EssenceStorageBlockEntity> {
    private static final int GLOW_SEGMENTS = 16;

    private final ItemRenderer items;
    private final Font font;

    public EssenceStorageRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        font = context.getFont();
    }

    private EssenceTier lastTier = null;
    private ItemStack lastStack = ItemStack.EMPTY;
    private int lastGlowColor = 0xffffff;

    @Override
    public void render(EssenceStorageBlockEntity entity, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        EssenceTier tier = EssenceStorageBlockEntity.displayTier(entity.stored());
        Level level = entity.getLevel();
        if (tier == null || level == null) {
            return;
        }

        Direction facing = entity.getBlockState().getValue(EssenceStorageBlock.FACING);
        int faceLight = LightTexture.FULL_BRIGHT;
        ItemStack stack = getStack(tier, level);
        int r = lastGlowColor >> 16 & 0xff;
        int g = lastGlowColor >> 8 & 0xff;
        int b = lastGlowColor & 0xff;
        float pulse = 0.88f + 0.12f * Mth.sin((level.getGameTime() + partialTick) * 0.08f);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5f);
        pose.mulPose(Axis.YN.rotationDegrees(facing.toYRot()));
        pose.translate(0, 0, 0.45f);

        Matrix4f matrix = pose.last().pose();
        VertexConsumer glow = buffers.getBuffer(GlowRenderType.INSTANCE);
        drawGlow(matrix, glow, 0f, 0.04f, -0.005f, 0.36f, r, g, b, (int) (140 * pulse));
        drawGlow(matrix, glow, 0f, 0.05f, -0.003f, 0.22f, toWhite(r), toWhite(g), toWhite(b), (int) (170 * pulse));

        pose.pushPose();
        pose.translate(0, 0.05, 0);
        pose.scale(0.5f, 0.5f, 0.01f);
        pose.last().normal().identity().rotateX((float) (-Math.PI / 2));
        items.renderStatic(stack, ItemDisplayContext.GUI, faceLight, OverlayTexture.NO_OVERLAY,
            pose, buffers, level, 0);
        pose.popPose();

        String count = EssenceStorageScreen.formatCount(entity.stored() / tier.getMultiplier());
        pose.translate(0, -0.19, 0.006f);
        pose.scale(0.013f, -0.013f, 0.013f);
        font.drawInBatch(count, -font.width(count) / 2.0f, 0, 0xffffffff, false,
            pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, faceLight);
        pose.popPose();
    }

    private static int toWhite(int channel) {
        return channel + (255 - channel) * 3 / 10;
    }

    private static void drawGlow(Matrix4f matrix, VertexConsumer consumer, float cx, float cy, float z, float radius,
                                 int r, int g, int b, int centerAlpha) {
        for (int i = 0; i < GLOW_SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / GLOW_SEGMENTS;
            double a1 = Math.PI * 2 * (i + 1) / GLOW_SEGMENTS;
            float x0 = cx + (float) Math.cos(a0) * radius;
            float y0 = cy + (float) Math.sin(a0) * radius;
            float x1 = cx + (float) Math.cos(a1) * radius;
            float y1 = cy + (float) Math.sin(a1) * radius;
            consumer.vertex(matrix, cx, cy, z).color(r, g, b, centerAlpha).endVertex();
            consumer.vertex(matrix, cx, cy, z).color(r, g, b, centerAlpha).endVertex();
            consumer.vertex(matrix, x0, y0, z).color(r, g, b, 0).endVertex();
            consumer.vertex(matrix, x1, y1, z).color(r, g, b, 0).endVertex();
        }
    }

    public ItemStack getStack(EssenceTier tier, Level level) {
        if (!tier.equals(this.lastTier) || this.lastStack.isEmpty()) {
            this.lastTier = tier;
            this.lastStack = tier.getStack();
            this.lastGlowColor = sampleGlowColor(this.lastStack, level);
        }
        return this.lastStack;
    }

    private int sampleGlowColor(ItemStack stack, Level level) {
        if (stack.isEmpty()) {
            return 0xffffff;
        }
        TextureAtlasSprite sprite = items.getModel(stack, level, null, 0).getParticleIcon();
        NativeImage image = sprite.contents().getOriginalImage();
        if (image == null) {
            return 0xffffff;
        }
        long r = 0;
        long g = 0;
        long b = 0;
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int abgr = image.getPixelRGBA(x, y);
                if ((abgr >>> 24 & 0xff) <= 128) {
                    continue;
                }
                r += abgr & 0xff;
                g += abgr >>> 8 & 0xff;
                b += abgr >>> 16 & 0xff;
                count++;
            }
        }
        if (count == 0) {
            return 0xffffff;
        }
        int ar = (int) (r / count);
        int ag = (int) (g / count);
        int ab = (int) (b / count);
        int max = Math.max(1, Math.max(ar, Math.max(ag, ab)));
        return (ar * 255 / max) << 16 | (ag * 255 / max) << 8 | ab * 255 / max;
    }

    private static final class GlowRenderType extends RenderType {
        static final RenderType INSTANCE = create("mes_monitor_glow", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 256, false, true,
            CompositeState.builder()
                .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                .setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setWriteMaskState(COLOR_WRITE)
                .setCullState(NO_CULL)
                .createCompositeState(false));

        private GlowRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                               boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }
    }
}
