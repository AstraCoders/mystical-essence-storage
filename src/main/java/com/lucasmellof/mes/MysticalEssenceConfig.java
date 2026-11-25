package com.lucasmellof.mes;

import com.lucasmellof.mes.storage.EssenceStorage;
import net.minecraftforge.common.ForgeConfigSpec;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class MysticalEssenceConfig {
    public static final ForgeConfigSpec SERVER_CONFIG;
    public static final ForgeConfigSpec.IntValue CAPACITY;

    static {
        var builder = new ForgeConfigSpec.Builder();
        CAPACITY = builder.comment("Capacity per block in Inferium equivalents. Lowering it preserves existing contents.")
                           .defineInRange("capacity", EssenceStorage.DEFAULT_CAPACITY, 1, Integer.MAX_VALUE);
        SERVER_CONFIG = builder.build();
    }
}
