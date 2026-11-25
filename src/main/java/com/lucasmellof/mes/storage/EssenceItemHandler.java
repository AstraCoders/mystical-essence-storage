package com.lucasmellof.mes.storage;

import com.lucasmellof.mes.MysticalEssenceConfig;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class EssenceItemHandler implements IItemHandler {
    private final EssenceStorageBlockEntity entity;

    public EssenceItemHandler(EssenceStorageBlockEntity entity) {
        this.entity = entity;
    }

    @Override
    public int getSlots() {
        return EssenceTier.TIERS.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        EssenceTier tier = EssenceTier.TIERS[slot];
        long stored = entity.stored();
        return !entity.isRemoved() && stored >= tier.getMultiplier()
            && EssenceStorageBlockEntity.exposes(tier, stored, entity.mode())
            ? tier.getStack().copyWithCount((int) (stored / tier.getMultiplier()))
            : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!isItemValid(slot, stack) || entity.isRemoved()) {
            return stack;
        }
        long accepted = entity.insert(EssenceTier.TIERS[slot], stack.getCount(), simulate);
        return accepted == 0 ? stack : stack.copyWithCount(stack.getCount() - (int) accepted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        EssenceTier tier = EssenceTier.TIERS[slot];
        ItemStack item = tier.getStack();
        if (entity.isRemoved() || item.isEmpty()) {
            return ItemStack.EMPTY;
        }
        long extracted = entity.extract(tier, Math.min(amount, item.getMaxStackSize()), simulate);
        return item.copyWithCount((int) extracted);
    }

    @Override
    public int getSlotLimit(int slot) {
        EssenceTier tier = EssenceTier.TIERS[slot];
        return tier.getStack().isEmpty() ? 0 : (int) (MysticalEssenceConfig.CAPACITY.get() / tier.getMultiplier());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        ItemStack item = EssenceTier.TIERS[slot].getStack();
        return !item.isEmpty()
                && !stack.isEmpty()
                && !stack.hasTag()
                && stack.is(item.getItem());
    }
}
