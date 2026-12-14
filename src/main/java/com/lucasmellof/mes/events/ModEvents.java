package com.lucasmellof.mes.events;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.network.SyncEssenceTiersPacket;
import com.lucasmellof.mes.storage.EssenceTierManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
@EventBusSubscriber(modid = MysticalEssenceStorage.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class ModEvents {
    private ModEvents() {
    }

    @SubscribeEvent
    static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new EssenceTierManager());
    }

    @SubscribeEvent
    static void onDatapackSync(OnDatapackSyncEvent event) {
        SyncEssenceTiersPacket packet = new SyncEssenceTiersPacket(EssenceTierManager.tiers());
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), packet);
        } else {
            PacketDistributor.sendToAllPlayers(packet);
        }
    }
}
