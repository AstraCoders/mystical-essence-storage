package com.lucasmellof.mes.network;

import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.storage.EssenceTierManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 13/12/2026
 */
public record SyncEssenceTiersPacket(List<EssenceTier> tiers) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncEssenceTiersPacket> TYPE =
            new CustomPacketPayload.Type<>(MysticalEssenceStorage.of("sync_essence_tiers"));

    public static final StreamCodec<FriendlyByteBuf, SyncEssenceTiersPacket> STREAM_CODEC =
            StreamCodec.of(SyncEssenceTiersPacket::encode, SyncEssenceTiersPacket::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void encode(FriendlyByteBuf buf, SyncEssenceTiersPacket packet) {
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

    public static void handle(SyncEssenceTiersPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> EssenceTierManager.setClientTiers(packet.tiers));
    }
}
