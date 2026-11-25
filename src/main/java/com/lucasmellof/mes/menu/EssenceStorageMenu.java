package com.lucasmellof.mes.menu;

import com.lucasmellof.mes.storage.EssenceStorageMode;
import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import com.lucasmellof.mes.registry.ModRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class EssenceStorageMenu extends AbstractContainerMenu {
    public static final int MODE_BUTTON = EssenceTier.TIERS.length;
    public static final int QUICK_MOVE_BUTTON_START = MODE_BUTTON + 1;
    public static final int RIGHT_CLICK_BUTTON_START = QUICK_MOVE_BUTTON_START + EssenceTier.TIERS.length;
    public static final int CLONE_BUTTON_START = RIGHT_CLICK_BUTTON_START + EssenceTier.TIERS.length;
    private final ContainerData data;
    private final EssenceStorageBlockEntity entity;

    public EssenceStorageMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    public EssenceStorageMenu(int id, Inventory inventory, EssenceStorageBlockEntity entity) {
        super(ModRegistry.STORAGE_MENU.get(), id);
        this.entity = entity;
        // Vanilla menu packets transmit each data entry as a signed short.
        data = entity == null ? new SimpleContainerData(5) : new ContainerData() {
            @Override
            public int get(int index) {
                return index == 4 ? entity.mode().ordinal() : (short) (entity.stored() >>> (index * 16));
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 5;
            }
        };
        addDataSlots(data);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 112 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 170));
        }
    }

    public long stored() {
        long stored = 0;
        for (int i = 0; i < 4; i++) {
            stored |= (data.get(i) & 0xffffL) << (i * 16);
        }
        return stored;
    }

    public EssenceStorageMode mode() {
        return EssenceStorageMode.fromIndex(data.get(4));
    }

    @Override
    public boolean stillValid(Player player) {
        return entity == null || (!entity.isRemoved() && player.level() == entity.getLevel()
            && player.distanceToSqr(entity.getBlockPos().getX() + 0.5, entity.getBlockPos().getY() + 0.5,
                entity.getBlockPos().getZ() + 0.5) <= 64);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (entity == null || !stillValid(player)) {
            return false;
        }
        if (id == MODE_BUTTON) {
            entity.cycleMode();
            return true;
        }
        if (id >= QUICK_MOVE_BUTTON_START && id < RIGHT_CLICK_BUTTON_START) {
            int tier = id - QUICK_MOVE_BUTTON_START;
            ItemStack stack = entity.items().extractItem(tier, Integer.MAX_VALUE, true);
            int available = stack.getCount();
            if (stack.isEmpty() || !moveItemStackTo(stack, 0, slots.size(), true)) {
                return false;
            }
            entity.items().extractItem(tier, available - stack.getCount(), false);
            return true;
        }
        if (id >= CLONE_BUTTON_START && id < CLONE_BUTTON_START + EssenceTier.TIERS.length) {
            if (!player.getAbilities().instabuild || !getCarried().isEmpty()) {
                return false;
            }
            ItemStack stack = entity.items().extractItem(id - CLONE_BUTTON_START, 1, true);
            if (stack.isEmpty()) {
                return false;
            }
            setCarried(stack.copyWithCount(stack.getMaxStackSize()));
            return true;
        }
        if (id >= RIGHT_CLICK_BUTTON_START && id < CLONE_BUTTON_START) {
            int tier = id - RIGHT_CLICK_BUTTON_START;
            ItemStack carried = getCarried();
            if (carried.isEmpty()) {
                int available = entity.items().extractItem(tier, Integer.MAX_VALUE, true).getCount();
                if (available == 0) {
                    return false;
                }
                setCarried(entity.items().extractItem(tier, (available + 1) / 2, false));
            } else {
                if (!entity.items().insertItem(tier, carried.copyWithCount(1), false).isEmpty()) {
                    return false;
                }
                setCarried(carried.copyWithCount(carried.getCount() - 1));
            }
            return true;
        }
        if (id < 0 || id >= EssenceTier.TIERS.length) {
            return false;
        }
        ItemStack carried = getCarried();
        ItemStack result = carried.isEmpty()
            ? entity.items().extractItem(id, Integer.MAX_VALUE, false)
            : entity.items().insertItem(id, carried, false);
        setCarried(result);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (entity == null || !stillValid(player)) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        for (int i = 0; i < EssenceTier.TIERS.length; i++) {
            if (entity.items().isItemValid(i, stack)) {
                ItemStack remainder = entity.items().insertItem(i, stack, false);
                if (remainder.getCount() < stack.getCount()) {
                    slot.set(remainder);
                    return stack.copy();
                }
                break;
            }
        }
        return ItemStack.EMPTY;
    }
}

