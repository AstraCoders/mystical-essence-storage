package com.lucasmellof.mes.registry;

import com.lucasmellof.mes.menu.EssenceStorageMenu;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.block.EssenceStorageBlock;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class ModRegistry {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MysticalEssenceStorage.MODID);
    static final RegistryObject<Block> STORAGE_BLOCK = BLOCKS.register(
            "compacting_essence_storage", () -> new EssenceStorageBlock(BlockBehaviour.Properties.copy(Blocks.STONE)));
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MysticalEssenceStorage.MODID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MysticalEssenceStorage.MODID);



    public static final RegistryObject<BlockEntityType<EssenceStorageBlockEntity>> STORAGE_ENTITY = ENTITIES.register(
            "compacting_essence_storage",
            () -> BlockEntityType.Builder.of(EssenceStorageBlockEntity::new, STORAGE_BLOCK.get())
                    .build(null));
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MysticalEssenceStorage.MODID);
    public static final RegistryObject<MenuType<EssenceStorageMenu>> STORAGE_MENU = MENUS.register(
            "compacting_essence_storage", () -> new MenuType<>(EssenceStorageMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryObject<Item> STORAGE_ITEM = ITEMS.register(
            "compacting_essence_storage", () -> new BlockItem(STORAGE_BLOCK.get(), new Item.Properties().stacksTo(1)));

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
    }
}
