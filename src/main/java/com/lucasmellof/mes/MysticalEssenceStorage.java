package com.lucasmellof.mes;

import com.lucasmellof.mes.network.ModNetwork;
import com.lucasmellof.mes.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
@Mod(MysticalEssenceStorage.MODID)
public class MysticalEssenceStorage {
    public static final String MODID = "mysticalessencestorage";


    public MysticalEssenceStorage(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.SERVER, MysticalEssenceConfig.SERVER_CONFIG);
        IEventBus modEventBus = context.getModEventBus();
        ModRegistry.init(modEventBus);
        ModNetwork.init();
    }

    public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
