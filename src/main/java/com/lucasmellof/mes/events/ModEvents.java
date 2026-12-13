package com.lucasmellof.mes.events;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.network.ModNetwork;
import com.lucasmellof.mes.network.SyncEssenceTiersPacket;
import com.lucasmellof.mes.storage.EssenceTierManager;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
@Mod.EventBusSubscriber(modid = MysticalEssenceStorage.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(event::getPlayer), packet);
        } else {
            ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
        }
    }
}
