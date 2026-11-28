package com.haoling.matrixmonitor;

import com.mojang.serialization.MapCodec;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

public class ReceiverBlock extends BaseEntityBlock {
    public static final MapCodec<ReceiverBlock> CODEC = simpleCodec(ReceiverBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public ReceiverBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReceiverBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, MatrixMonitorMod.RECEIVER_BE.get(), ReceiverBlockEntity::serverTick);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ReceiverBlockEntity be ? be.getData().analog() : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(MatrixMonitorMod.LINK_CARD.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ReceiverBlockEntity be) {
                GlobalPos link = stack.get(MatrixMonitorMod.LINK.get());
                if (link == null) {
                    player.displayClientMessage(Component.translatable("message.matrixmonitor.card_empty"), true);
                } else {
                    be.setLink(link);
                    player.displayClientMessage(Component.translatable("message.matrixmonitor.linked",
                            link.pos().getX(), link.pos().getY(), link.pos().getZ()), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ReceiverBlockEntity be) {
            switch (be.getStatus()) {
                case ReceiverBlockEntity.UNLINKED -> player.displayClientMessage(Component.translatable("message.matrixmonitor.unlinked"), false);
                case ReceiverBlockEntity.OFFLINE -> player.displayClientMessage(Component.translatable("message.matrixmonitor.offline"), false);
                case ReceiverBlockEntity.NO_MATRIX -> player.displayClientMessage(Component.translatable("message.matrixmonitor.sender_no_matrix"), false);
                default -> {
                    MatrixData d = be.getData();
                    player.displayClientMessage(Component.translatable("message.matrixmonitor.energy",
                            EnergyDisplay.of(d.energy()).getTextComponent(), EnergyDisplay.of(d.max()).getTextComponent(),
                            String.format("%.1f", d.fraction() * 100)), false);
                    player.displayClientMessage(Component.translatable("message.matrixmonitor.rates",
                            EnergyDisplay.of(d.input()).getTextComponent(), EnergyDisplay.of(d.output()).getTextComponent(),
                            EnergyDisplay.of(d.maxTransfer()).getTextComponent()), false);
                    player.displayClientMessage(Component.translatable("message.matrixmonitor.parts", d.cells(), d.providers()), false);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
