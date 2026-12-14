package com.lucasmellof.mes.storage;

import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.Lazy;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public final class EssenceTier {
    private final ResourceLocation id;
    private final ResourceLocation itemId;
    private final long multiplier;
    private final Lazy<ItemStack> item = Lazy.of(this::resolveItem);

    public EssenceTier(ResourceLocation id, ResourceLocation itemId, long multiplier) {
        this.id = id;
        this.itemId = itemId;
        this.multiplier = multiplier;
    }

    private ItemStack resolveItem() {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceLocation getItemId() {
        return itemId;
    }

    public long getMultiplier() {
        return multiplier;
    }

    public ItemStack getStack() {
        return item.get();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof EssenceTier other
            && id.equals(other.id) && itemId.equals(other.itemId) && multiplier == other.multiplier;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, itemId, multiplier);
    }
}
