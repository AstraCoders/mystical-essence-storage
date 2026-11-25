package com.lucasmellof.mes.events;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.client.EssenceStorageRenderer;
import com.lucasmellof.mes.client.EssenceStorageScreen;
import com.lucasmellof.mes.registry.ModRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, modid = MysticalEssenceStorage.MODID, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModRegistry.STORAGE_ITEM.get());
        }
    }

    @SubscribeEvent
    static void register(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModRegistry.STORAGE_MENU.get(), EssenceStorageScreen::new));
    }

    @SubscribeEvent
    static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.STORAGE_ENTITY.get(), EssenceStorageRenderer::new);
    }
}
