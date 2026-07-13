package org.alku.airdrop.client;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.alku.airdrop.network.AirdropTrackPacket;

public final class AirdropTrackClientHandler {
    private static final long UPDATE_INTERVAL_MS = 250L;
    private static Vec3 previousTarget;
    private static Vec3 target;
    private static long updateTime;

    private AirdropTrackClientHandler() {
    }

    public static void setTarget(AirdropTrackPacket packet) {
        if (!packet.hasTarget()) {
            clearTarget();
            return;
        }

        Vec3 nextTarget = new Vec3(packet.targetX(), packet.targetY(), packet.targetZ());
        previousTarget = target == null ? nextTarget : getTargetPos();
        target = nextTarget;
        updateTime = Util.getMillis();
    }

    public static Vec3 getTargetPos() {
        if (target == null || previousTarget == null) {
            return target;
        }
        double progress = Mth.clamp((double) (Util.getMillis() - updateTime) / UPDATE_INTERVAL_MS, 0.0D, 1.0D);
        return previousTarget.lerp(target, progress);
    }

    public static void clearTarget() {
        previousTarget = null;
        target = null;
        updateTime = 0L;
    }
}
