package com.lucasmellof.mes.registry;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.block.EssenceStorageBlock;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import com.lucasmellof.mes.menu.EssenceStorageMenu;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class ModRegistry {

    private static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MysticalEssenceStorage.MODID);
    static final DeferredBlock<EssenceStorageBlock> STORAGE_BLOCK = BLOCKS.register(
            "compacting_essence_storage",
            () -> new EssenceStorageBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MysticalEssenceStorage.MODID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MysticalEssenceStorage.MODID);
    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MysticalEssenceStorage.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> ESSENCE_COMPONENT =
            DATA_COMPONENTS.registerComponentType("essence",
                    builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EssenceStorageBlockEntity>> STORAGE_ENTITY =
            ENTITIES.register("compacting_essence_storage",
                    () -> BlockEntityType.Builder.of(EssenceStorageBlockEntity::new, STORAGE_BLOCK.get())
                            .build(null));
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MysticalEssenceStorage.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<EssenceStorageMenu>> STORAGE_MENU = MENUS.register(
            "compacting_essence_storage", () -> new MenuType<>(EssenceStorageMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredItem<BlockItem> STORAGE_ITEM = ITEMS.register(
            "compacting_essence_storage", () -> new BlockItem(STORAGE_BLOCK.get(), new Item.Properties().stacksTo(1)));

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        DATA_COMPONENTS.register(bus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                STORAGE_ENTITY.get(),
                (entity, side) -> entity.isRemoved() ? null : entity.items());
    }
}
