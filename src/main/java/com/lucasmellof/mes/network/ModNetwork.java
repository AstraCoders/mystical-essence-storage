package com.lucasmellof.mes.network;

import com.lucasmellof.mes.MysticalEssenceStorage;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        MysticalEssenceStorage.of("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void init() {
        CHANNEL.messageBuilder(SyncEssenceTiersPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncEssenceTiersPacket::encode)
            .decoder(SyncEssenceTiersPacket::decode)
            .consumerMainThread(SyncEssenceTiersPacket::handle)
            .add();
    }
}
