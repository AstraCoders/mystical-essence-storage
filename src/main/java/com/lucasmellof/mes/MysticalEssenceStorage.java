package com.lucasmellof.mes;

import com.lucasmellof.mes.network.ModNetwork;
import com.lucasmellof.mes.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
@Mod(MysticalEssenceStorage.MODID)
public class MysticalEssenceStorage {
    public static final String MODID = "mysticalessencestorage";

    public MysticalEssenceStorage(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, MysticalEssenceConfig.SERVER_CONFIG);
        ModRegistry.init(modEventBus);
        modEventBus.addListener(ModNetwork::register);
        modEventBus.addListener(ModRegistry::registerCapabilities);
    }

    public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
