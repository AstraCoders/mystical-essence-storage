package com.lucasmellof.mes.storage;

import com.lucasmellof.mes.MysticalEssenceConfig;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.neoforged.neoforge.items.IItemHandler;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class EssenceItemHandler implements IItemHandler {
    private final EssenceStorageBlockEntity entity;

    public EssenceItemHandler(EssenceStorageBlockEntity entity) {
        this.entity = entity;
    }

    private static EssenceTier tier(int slot) {
        List<EssenceTier> tiers = EssenceTierManager.tiers();
        return slot >= 0 && slot < tiers.size() ? tiers.get(slot) : null;
    }

    @Override
    public int getSlots() {
        return EssenceTierManager.tiers().size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        EssenceTier tier = tier(slot);
        if (tier == null) {
            return ItemStack.EMPTY;
        }
        long stored = entity.stored();
        return !entity.isRemoved() && stored >= tier.getMultiplier()
            && !tier.getStack().isEmpty()
            ? tier.getStack().copyWithCount((int) (stored / tier.getMultiplier()))
            : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        EssenceTier tier = tier(slot);
        if (tier == null || !isItemValid(slot, stack) || entity.isRemoved()) {
            return stack;
        }
        long accepted = entity.insert(tier, stack.getCount(), simulate);
        return accepted == 0 ? stack : stack.copyWithCount(stack.getCount() - (int) accepted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        EssenceTier tier = tier(slot);
        if (tier == null) {
            return ItemStack.EMPTY;
        }
        ItemStack item = tier.getStack();
        if (entity.isRemoved() || item.isEmpty()) {
            return ItemStack.EMPTY;
        }
        long extracted = entity.extract(tier, Math.min(amount, item.getMaxStackSize()), simulate);
        return item.copyWithCount((int) extracted);
    }

    @Override
    public int getSlotLimit(int slot) {
        EssenceTier tier = tier(slot);
        return tier == null || tier.getStack().isEmpty() ? 0 : (int) (MysticalEssenceConfig.CAPACITY.get() / tier.getMultiplier());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        EssenceTier tier = tier(slot);
        ItemStack item = tier == null ? ItemStack.EMPTY : tier.getStack();
        return !item.isEmpty()
                && !stack.isEmpty()
                && stack.getComponentsPatch().isEmpty()
                && stack.is(item.getItem());
    }
}
