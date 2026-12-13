package com.lucasmellof.mes.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
public final class EssenceTierManager extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();
    private static volatile List<EssenceTier> tiers = List.of();

    public EssenceTierManager() {
        super(GSON, "essence_tiers");
    }

    public static List<EssenceTier> tiers() {
        return tiers;
    }

    public static void setClientTiers(List<EssenceTier> synced) {
        tiers = List.copyOf(synced);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        List<EssenceTier> loaded = new ArrayList<>();
        entries.forEach((id, element) -> {
            try {
                JsonObject obj = GsonHelper.convertToJsonObject(element, "essence tier");
                if (obj.has("enabled") && !GsonHelper.getAsBoolean(obj, "enabled")) {
                    return;
                }
                ResourceLocation itemId = ResourceLocation.tryParse(GsonHelper.getAsString(obj, "item"));
                long multiplier = GsonHelper.getAsLong(obj, "multiplier");
                if (itemId == null || multiplier <= 0) {
                    LOGGER.warn("Skipping essence tier {}: invalid item or multiplier", id);
                    return;
                }
                Item item = ForgeRegistries.ITEMS.getValue(itemId);
                if (item == null || item == Items.AIR) {
                    return;
                }
                loaded.add(new EssenceTier(id, itemId, multiplier));
            } catch (RuntimeException e) {
                LOGGER.warn("Skipping malformed essence tier {}", id, e);
            }
        });
        loaded.sort(Comparator.comparingLong(EssenceTier::getMultiplier).thenComparing(EssenceTier::getId));
        tiers = List.copyOf(loaded);
    }
}
