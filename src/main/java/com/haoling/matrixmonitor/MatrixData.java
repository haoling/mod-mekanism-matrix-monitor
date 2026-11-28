package com.haoling.matrixmonitor;

import net.minecraft.nbt.CompoundTag;

/** インダクションマトリクスの状態スナップショット（値の単位は Mekanism 内部の J）。 */
public record MatrixData(long energy, long max, long input, long output, long maxTransfer, int cells, int providers) {
    public static final MatrixData EMPTY = new MatrixData(0, 0, 0, 0, 0, 0, 0);

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("energy", energy);
        t.putLong("max", max);
        t.putLong("input", input);
        t.putLong("output", output);
        t.putLong("maxTransfer", maxTransfer);
        t.putInt("cells", cells);
        t.putInt("providers", providers);
        return t;
    }

    public static MatrixData load(CompoundTag t) {
        return new MatrixData(t.getLong("energy"), t.getLong("max"), t.getLong("input"), t.getLong("output"),
                t.getLong("maxTransfer"), t.getInt("cells"), t.getInt("providers"));
    }

    public double fraction() {
        return max <= 0 ? 0 : Math.min(1.0, (double) energy / (double) max);
    }

    /** コンパレーター用 0..15。空なら 0、少しでもあれば 1 以上。 */
    public int analog() {
        if (max <= 0 || energy <= 0) return 0;
        return 1 + (int) Math.floor(fraction() * 14.0);
    }
}
