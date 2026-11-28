package com.haoling.matrixmonitor;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class LinkCardItem extends Item {
    public LinkCardItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.has(MatrixMonitorMod.LINK.get())) {
            if (!level.isClientSide) {
                stack.remove(MatrixMonitorMod.LINK.get());
                player.displayClientMessage(Component.translatable("message.matrixmonitor.card_cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(MatrixMonitorMod.LINK.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos link = stack.get(MatrixMonitorMod.LINK.get());
        if (link == null) {
            tooltip.add(Component.translatable("tooltip.matrixmonitor.card_empty"));
        } else {
            tooltip.add(Component.translatable("tooltip.matrixmonitor.card_linked",
                    link.pos().getX(), link.pos().getY(), link.pos().getZ()));
        }
    }
}
