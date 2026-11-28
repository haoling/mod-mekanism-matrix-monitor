package com.haoling.matrixmonitor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import javax.annotation.Nullable;

public class ReceiverBlockEntity extends BlockEntity {
    public static final int UNLINKED = 0;
    public static final int OK = 1;
    public static final int NO_MATRIX = 2;
    public static final int OFFLINE = 3; // 送信機側のチャンクが未ロード / 送信機が無い

    @Nullable
    private GlobalPos link;
    private MatrixData data = MatrixData.EMPTY;
    private int status = UNLINKED;

    public ReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(MatrixMonitorMod.RECEIVER_BE.get(), pos, state);
    }

    @Nullable
    public GlobalPos getLink() {
        return link;
    }

    public MatrixData getData() {
        return data;
    }

    public int getStatus() {
        return status;
    }

    public void setLink(@Nullable GlobalPos link) {
        this.link = link;
        this.status = link == null ? UNLINKED : OFFLINE;
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null) {
            BlockState s = getBlockState();
            level.sendBlockUpdated(worldPosition, s, s, 3);
            level.updateNeighbourForOutputSignal(worldPosition, s.getBlock());
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ReceiverBlockEntity be) {
        if (level.getGameTime() % 10 != 5) return;
        be.refresh((ServerLevel) level);
    }

    private void refresh(ServerLevel level) {
        MatrixData newData = data;
        int newStatus;
        if (link == null) {
            newStatus = UNLINKED;
        } else {
            ServerLevel target = level.getServer().getLevel(link.dimension());
            if (target == null || !target.isLoaded(link.pos())
                    || !(target.getBlockEntity(link.pos()) instanceof SenderBlockEntity sender)) {
                newStatus = OFFLINE;
            } else {
                newStatus = sender.getStatus();
                if (newStatus == SenderBlockEntity.OK) newData = sender.getData();
            }
        }
        if (newStatus != status || !newData.equals(data)) {
            boolean analogChanged = newData.analog() != data.analog();
            status = newStatus;
            data = newData;
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            if (analogChanged) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (link != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, link).result().ifPresent(t -> tag.put("link", t));
        }
        tag.put("data", data.save());
        tag.putInt("status", status);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        link = tag.contains("link")
                ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("link")).result().orElse(null) : null;
        data = MatrixData.load(tag.getCompound("data"));
        status = tag.getInt("status");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
