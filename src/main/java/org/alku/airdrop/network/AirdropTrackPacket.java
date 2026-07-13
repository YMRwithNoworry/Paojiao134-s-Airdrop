package org.alku.airdrop.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import org.alku.airdrop.client.AirdropTrackClientHandler;

public record AirdropTrackPacket(boolean hasTarget, double targetX, double targetY, double targetZ) {
    public static AirdropTrackPacket forPosition(Vec3 target) {
        return new AirdropTrackPacket(true, target.x, target.y, target.z);
    }

    public static AirdropTrackPacket clear() {
        return new AirdropTrackPacket(false, 0.0D, 0.0D, 0.0D);
    }

    public static void encode(AirdropTrackPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.hasTarget);
        if (packet.hasTarget) {
            buffer.writeDouble(packet.targetX);
            buffer.writeDouble(packet.targetY);
            buffer.writeDouble(packet.targetZ);
        }
    }

    public static AirdropTrackPacket decode(FriendlyByteBuf buffer) {
        if (!buffer.readBoolean()) {
            return clear();
        }
        return forPosition(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
    }

    public static void handle(AirdropTrackPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> AirdropTrackClientHandler.setTarget(packet));
        context.setPacketHandled(true);
    }
}
