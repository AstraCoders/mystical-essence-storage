package com.lucasmellof.mes.storage;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.registries.ForgeRegistries;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public enum EssenceTier {
    INFERIUM("inferium", 1),
    PRUDENTIUM("prudentium", 4),
    TERTIUM("tertium", 16),
    IMPERIUM("imperium", 64),
    SUPREMIUM("supremium", 256),
    INSANIUM("mysticalagradditions", "insanium", 1024);

    public static final EssenceTier[] TIERS = values();

    private final long multiplier;
    private final ResourceLocation itemId;

    private final Lazy<ItemStack> item = Lazy.of(this::getAsItem);

    EssenceTier(String name, long multiplier) {
        this("mysticalagriculture", name, multiplier);
    }

    EssenceTier(String namespace, String name, long multiplier) {
        this.itemId = ResourceLocation.fromNamespaceAndPath(namespace, name + "_essence");
        this.multiplier = multiplier;
    }

    private ItemStack getAsItem() {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    public long getMultiplier() {
        return multiplier;
    }

    public ItemStack getStack() {
        return item.get();
    }

}
