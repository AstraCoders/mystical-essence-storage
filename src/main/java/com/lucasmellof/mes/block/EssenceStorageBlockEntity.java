package com.lucasmellof.mes.block;

import com.lucasmellof.mes.MysticalEssenceConfig;
import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.registry.ModRegistry;
import com.lucasmellof.mes.storage.EssenceItemHandler;
import com.lucasmellof.mes.storage.EssenceStorage;
import com.lucasmellof.mes.storage.EssenceTierManager;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public final class EssenceStorageBlockEntity extends BlockEntity {
    private final EssenceStorage storage = new EssenceStorage(MysticalEssenceConfig.CAPACITY::get);
    private final EssenceItemHandler items = new EssenceItemHandler(this);
    private LazyOptional<IItemHandler> capability = LazyOptional.of(() -> items);

    public EssenceStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.STORAGE_ENTITY.get(), pos, state);
    }

    public static @Nullable EssenceTier displayTier(long balance) {
        List<EssenceTier> tiers = EssenceTierManager.tiers();
        for (int i = tiers.size() - 1; i >= 0; i--) {
            EssenceTier tier = tiers.get(i);
            if (balance >= tier.getMultiplier() && !tier.getStack().isEmpty()) {
                return tier;
            }
        }
        return null;
    }

    public long stored() {
        return storage.stored();
    }

    public IItemHandler items() {
        return items;
    }

    public long insert(EssenceTier tier, long amount, boolean simulate) {
        long previous = stored();
        long accepted = storage.insert(tier.getMultiplier(), amount, simulate);
        if (!simulate && accepted > 0) {
            balanceChanged(previous);
        }
        return accepted;
    }

    public long extract(EssenceTier tier, long amount, boolean simulate) {
        if (tier.getStack().isEmpty()) {
            return 0;
        }
        long previous = stored();
        long extracted = storage.extract(tier.getMultiplier(), amount, simulate);
        if (!simulate && extracted > 0) {
            balanceChanged(previous);
        }
        return extracted;
    }

    private void balanceChanged(long previous) {
        setChanged();
        if (level == null || level.isClientSide) {
            return;
        }
        EssenceTier before = displayTier(previous);
        EssenceTier after = displayTier(stored());
        if (before != after || (after != null && previous / after.getMultiplier() != stored() / after.getMultiplier())) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("Essence", stored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        storage.restore(tag.getLong("Essence"));
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER && !isRemoved()
                ? capability.cast()
                : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        capability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        capability = LazyOptional.of(() -> items);
    }
}
