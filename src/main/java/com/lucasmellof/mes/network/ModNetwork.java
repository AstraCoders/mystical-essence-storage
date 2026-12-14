package com.lucasmellof.mes.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
public final class ModNetwork {
    private static final String PROTOCOL = "1";

    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL);
        registrar.playToClient(
                SyncEssenceTiersPacket.TYPE,
                SyncEssenceTiersPacket.STREAM_CODEC,
                SyncEssenceTiersPacket::handle);
    }
}
