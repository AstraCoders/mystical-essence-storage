package com.lucasmellof.mes.storage;

import java.util.function.IntSupplier;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public class EssenceStorage {
    public static final int DEFAULT_CAPACITY = Integer.MAX_VALUE;

    private final IntSupplier capacity;
    private long stored;

    public EssenceStorage(IntSupplier capacity) {
        this.capacity = capacity;
    }

    public long stored() {
        return stored;
    }

    public void restore(long stored) {
        this.stored = Math.max(0, Math.min(Integer.MAX_VALUE, stored));
    }

    public long insert(long multiplier, long amount, boolean simulate) {
        long accepted = Math.max(0, Math.min(amount, (capacity.getAsInt() - stored) / multiplier));
        if (!simulate) {
            stored += accepted * multiplier;
        }
        return accepted;
    }

    public long extract(long multiplier, long amount, boolean simulate) {
        long extracted = Math.max(0, Math.min(amount, stored / multiplier));
        if (!simulate) {
            stored -= extracted * multiplier;
        }
        return extracted;
    }
}
