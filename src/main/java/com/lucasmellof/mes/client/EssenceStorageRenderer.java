package com.lucasmellof.mes.client;

import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.block.EssenceStorageBlock;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class EssenceStorageRenderer implements BlockEntityRenderer<EssenceStorageBlockEntity> {
    private final ItemRenderer items;
    private final Font font;

    public EssenceStorageRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        font = context.getFont();
    }

    private EssenceTier lastTier = null;
    private ItemStack lastStack = ItemStack.EMPTY;

    @Override
    public void render(EssenceStorageBlockEntity entity, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        EssenceTier tier = EssenceStorageBlockEntity.displayTier(entity.stored());
        if (tier == null || entity.getLevel() == null) {
            return;
        }

        Direction facing = entity.getBlockState().getValue(EssenceStorageBlock.FACING);
        int faceLight = LevelRenderer.getLightColor(entity.getLevel(), entity.getBlockPos().relative(facing));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YN.rotationDegrees(facing.toYRot()));
        pose.translate(0, 0, 0.515);
        pose.pushPose();
        pose.translate(0, 0.11, 0);
        pose.scale(0.68f, 0.68f, 0.68f);
        items.renderStatic(getStack(tier), ItemDisplayContext.FIXED, faceLight, overlay,
            pose, buffers, entity.getLevel(), 0);
        pose.popPose();

        String count = EssenceStorageScreen.formatCount(entity.stored() / tier.getMultiplier());
        pose.translate(0, -0.19, 0);
        pose.scale(0.013f, -0.013f, -0.013f);
        font.drawInBatch(count, -font.width(count) / 2.0f, 0, 0xffeeeeee, false,
            pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, faceLight);
        pose.popPose();
    }

    public ItemStack getStack(EssenceTier tier) {
        if (tier != this.lastTier || this.lastStack.isEmpty()) {
            this.lastTier = tier;
            this.lastStack = tier.getStack();
        }
        return this.lastStack;
    }
}
