package com.haoling.matrixmonitor.client;

import com.haoling.matrixmonitor.MatrixData;
import com.haoling.matrixmonitor.ReceiverBlock;
import com.haoling.matrixmonitor.ReceiverBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

/** 受信機の前面に蓄電量バーと数値を直接描画する。 */
public class ReceiverRenderer implements BlockEntityRenderer<ReceiverBlockEntity> {
    private static final int FULL_BRIGHT = 15728880;
    private static final float PX = 80f; // 前面の幅（フォントピクセル）
    private final Font font;

    public ReceiverRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.getFont();
    }

    @Override
    public void render(ReceiverBlockEntity be, float partial, PoseStack ps, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = be.getBlockState().getValue(ReceiverBlock.FACING);
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        ps.translate(0, 0, 0.5 + 0.004);
        float s = 1f / PX;
        ps.scale(s, -s, s);

        Matrix4f mat = ps.last().pose();
        // 画面の暗い背景
        quad(buffers, mat, -36, -36, 36, 36, 0xFF101814, 0f);

        MatrixData d = be.getData();
        switch (be.getStatus()) {
            case ReceiverBlockEntity.UNLINKED -> center(buffers, mat, Component.translatable("display.matrixmonitor.unlinked"), 0, 0xFFAAAAAA);
            case ReceiverBlockEntity.OFFLINE -> center(buffers, mat, Component.translatable("display.matrixmonitor.offline"), 0, 0xFFFF5555);
            case ReceiverBlockEntity.NO_MATRIX -> center(buffers, mat, Component.translatable("display.matrixmonitor.no_matrix"), 0, 0xFFFFAA00);
            default -> {
                double f = d.fraction();
                center(buffers, mat, Component.literal(String.format("%.1f%%", f * 100)), -31, 0xFF55FF99);
                // バー
                quad(buffers, mat, -32, -21, 32, -11, 0xFF2A332E, -0.01f);
                int color = f < 0.2 ? 0xFFFF5555 : (f < 0.5 ? 0xFFFFAA00 : 0xFF33DD77);
                if (f > 0) quad(buffers, mat, -31, -20, -31 + (float) (62 * f), -12, color, -0.02f);
                center(buffers, mat, EnergyDisplay.of(d.energy()).getTextComponent(), -6, 0xFFAAFFCC);
                center(buffers, mat, Component.literal("/ ").append(EnergyDisplay.of(d.max()).getTextComponent()), 4, 0xFF88BBA0);
                center(buffers, mat, Component.literal("IN ").append(EnergyDisplay.of(d.input()).getTextComponent()).append("/t"), 15, 0xFF55FF55);
                center(buffers, mat, Component.literal("OUT ").append(EnergyDisplay.of(d.output()).getTextComponent()).append("/t"), 25, 0xFFFF7755);
            }
        }
        ps.popPose();
    }

    private void quad(MultiBufferSource buffers, Matrix4f mat, float x1, float y1, float x2, float y2, int argb, float z) {
        VertexConsumer vc = buffers.getBuffer(RenderType.gui());
        vc.addVertex(mat, x1, y2, z).setColor(argb);
        vc.addVertex(mat, x2, y2, z).setColor(argb);
        vc.addVertex(mat, x2, y1, z).setColor(argb);
        vc.addVertex(mat, x1, y1, z).setColor(argb);
    }

    /** 幅 70 に収まるよう縮小して中央揃えで描画する。 */
    private void center(MultiBufferSource buffers, Matrix4f baseMat, Component text, float y, int color) {
        int w = font.width(text);
        float k = w > 70 ? 70f / w : 1f;
        Matrix4f m = new Matrix4f(baseMat).translate(-w * k / 2f, y - 4f * k, -0.05f).scale(k, k, 1f);
        font.drawInBatch(text, 0, 0, color, false, m, buffers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
    }
}
