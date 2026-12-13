package com.lucasmellof.mes.network;

import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.storage.EssenceTierManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
public record SyncEssenceTiersPacket(List<EssenceTier> tiers) {
    public static void encode(SyncEssenceTiersPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.tiers.size());
        for (EssenceTier tier : packet.tiers) {
            buf.writeResourceLocation(tier.getId());
            buf.writeResourceLocation(tier.getItemId());
            buf.writeVarLong(tier.getMultiplier());
        }
    }

    public static SyncEssenceTiersPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<EssenceTier> tiers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            tiers.add(new EssenceTier(buf.readResourceLocation(), buf.readResourceLocation(), buf.readVarLong()));
        }
        return new SyncEssenceTiersPacket(tiers);
    }

    public static void handle(SyncEssenceTiersPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> EssenceTierManager.setClientTiers(packet.tiers));
        ctx.setPacketHandled(true);
    }
}
