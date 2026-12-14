package com.lucasmellof.mes.events;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.client.EssenceStorageRenderer;
import com.lucasmellof.mes.client.EssenceStorageScreen;
import com.lucasmellof.mes.registry.ModRegistry;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, modid = MysticalEssenceStorage.MODID, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModRegistry.STORAGE_ITEM.get());
        }
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.STORAGE_MENU.get(), EssenceStorageScreen::new);
    }

    @SubscribeEvent
    static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.STORAGE_ENTITY.get(), EssenceStorageRenderer::new);
    }
}
