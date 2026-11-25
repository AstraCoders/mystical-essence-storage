package com.lucasmellof.mes.storage;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public enum EssenceStorageMode {
    ALL,
    HIGHEST,
    INFERIUM;

    public static final EssenceStorageMode[] MODES = values();

    public static EssenceStorageMode fromIndex(int index) {
        return index >= 0 && index < MODES.length ? MODES[index] : ALL;
    }
}
