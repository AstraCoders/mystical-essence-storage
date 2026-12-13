package com.lucasmellof.mes.menu;

import com.lucasmellof.mes.storage.EssenceTierManager;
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
    public static final int ACTION_LEFT_CLICK = 0;
    public static final int ACTION_QUICK_MOVE = 1;
    public static final int ACTION_RIGHT_CLICK = 2;
    public static final int ACTION_CLONE = 3;

    /** Button ids are sent as a byte: 6 bits of tier index (max 64 tiers) and 2 bits of action. */
    public static int encodeButton(int tierIndex, int action) {
        return (tierIndex << 2) | (action & 3);
    }
    private final ContainerData data;
    private final EssenceStorageBlockEntity entity;

    public EssenceStorageMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    public EssenceStorageMenu(int id, Inventory inventory, EssenceStorageBlockEntity entity) {
        super(ModRegistry.STORAGE_MENU.get(), id);
        this.entity = entity;
        // Vanilla menu packets transmit each data entry as a signed short.
        data = entity == null ? new SimpleContainerData(4) : new ContainerData() {
            @Override
            public int get(int index) {
                return (short) (entity.stored() >>> (index * 16));
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
        addDataSlots(data);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 131 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 189));
        }
    }

    public long stored() {
        long stored = 0;
        for (int i = 0; i < 4; i++) {
            stored |= (data.get(i) & 0xffffL) << (i * 16);
        }
        return stored;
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
        int unsigned = id & 0xff;
        int tier = unsigned >>> 2;
        int action = unsigned & 3;
        if (tier >= EssenceTierManager.tiers().size()) {
            return false;
        }
        if (action == ACTION_QUICK_MOVE) {
            ItemStack stack = entity.items().extractItem(tier, Integer.MAX_VALUE, true);
            int available = stack.getCount();
            if (stack.isEmpty() || !moveItemStackTo(stack, 0, slots.size(), true)) {
                return false;
            }
            entity.items().extractItem(tier, available - stack.getCount(), false);
            return true;
        }
        if (action == ACTION_CLONE) {
            if (!player.getAbilities().instabuild || !getCarried().isEmpty()) {
                return false;
            }
            ItemStack stack = entity.items().extractItem(tier, 1, true);
            if (stack.isEmpty()) {
                return false;
            }
            setCarried(stack.copyWithCount(stack.getMaxStackSize()));
            return true;
        }
        if (action == ACTION_RIGHT_CLICK) {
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
        ItemStack carried = getCarried();
        ItemStack result = carried.isEmpty()
            ? entity.items().extractItem(tier, Integer.MAX_VALUE, false)
            : entity.items().insertItem(tier, carried, false);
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
        for (int i = 0; i < EssenceTierManager.tiers().size(); i++) {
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

