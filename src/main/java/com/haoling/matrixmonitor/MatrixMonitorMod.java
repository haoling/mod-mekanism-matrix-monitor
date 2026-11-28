package com.haoling.matrixmonitor;

import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@Mod(MatrixMonitorMod.MODID)
public class MatrixMonitorMod {
    public static final String MODID = "matrixmonitor";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(3.5f, 6.0f).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<SenderBlock> SENDER = BLOCKS.registerBlock("matrix_sender", p -> new SenderBlock(props()));
    public static final DeferredBlock<ReceiverBlock> RECEIVER = BLOCKS.registerBlock("matrix_receiver", p -> new ReceiverBlock(props()));

    public static final DeferredItem<?> SENDER_ITEM = ITEMS.registerSimpleBlockItem("matrix_sender", SENDER);
    public static final DeferredItem<?> RECEIVER_ITEM = ITEMS.registerSimpleBlockItem("matrix_receiver", RECEIVER);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINK = COMPONENTS.registerComponentType("link",
            b -> b.persistent(GlobalPos.CODEC).networkSynchronized(
                    ByteBufCodecs.fromCodecWithRegistries(GlobalPos.CODEC)));

    public static final DeferredItem<LinkCardItem> LINK_CARD = ITEMS.registerItem("link_card", p -> new LinkCardItem(p.stacksTo(1)));

    public static final Supplier<BlockEntityType<SenderBlockEntity>> SENDER_BE = BLOCK_ENTITIES.register("matrix_sender",
            () -> BlockEntityType.Builder.of(SenderBlockEntity::new, SENDER.get()).build(null));
    public static final Supplier<BlockEntityType<ReceiverBlockEntity>> RECEIVER_BE = BLOCK_ENTITIES.register("matrix_receiver",
            () -> BlockEntityType.Builder.of(ReceiverBlockEntity::new, RECEIVER.get()).build(null));

    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.matrixmonitor"))
            .icon(() -> RECEIVER_ITEM.get().getDefaultInstance())
            .displayItems((params, out) -> {
                out.accept(SENDER_ITEM.get());
                out.accept(RECEIVER_ITEM.get());
                out.accept(LINK_CARD.get());
            }).build());

    public MatrixMonitorMod(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        COMPONENTS.register(bus);
        TABS.register(bus);
    }
}
