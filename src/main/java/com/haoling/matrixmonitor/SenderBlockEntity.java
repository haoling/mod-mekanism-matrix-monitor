package com.haoling.matrixmonitor;

import mekanism.common.content.matrix.MatrixMultiblockData;
import mekanism.common.Mekanism;
import mekanism.common.lib.multiblock.IMultiblockBase;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 隣接するインダクションマトリクス（ケーシング/ポート）から状態を読み取る。 */
public class SenderBlockEntity extends BlockEntity {
    public static final int OK = 1;
    public static final int NO_MATRIX = 2;

    private MatrixData data = MatrixData.EMPTY;
    private int status = NO_MATRIX;

    public SenderBlockEntity(BlockPos pos, BlockState state) {
        super(MatrixMonitorMod.SENDER_BE.get(), pos, state);
    }

    public MatrixData getData() {
        return data;
    }

    public int getStatus() {
        return status;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SenderBlockEntity be) {
        if (level.getGameTime() % 10 != 0) return;
        be.scan(level, pos);
    }

    private void scan(Level level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos np = pos.relative(d);
            if (!level.isLoaded(np)) continue;
            // ケーシング/ポートだけでなく、構造用ガラスなど、マトリクスの外壁になれるブロックも対象
            if (level.getBlockEntity(np) instanceof IMultiblockBase mb) {
                MultiblockData md = mb.getMultiblockData(Mekanism.matrixManager);
                if (md instanceof MatrixMultiblockData m && m.isFormed()) {
                    data = new MatrixData(m.getEnergy(), m.getStorageCap(), m.getLastInput(), m.getLastOutput(),
                            m.getTransferCap(), m.getCellCount(), m.getProviderCount());
                    status = OK;
                    return;
                }
            }
        }
        status = NO_MATRIX;
    }
}
