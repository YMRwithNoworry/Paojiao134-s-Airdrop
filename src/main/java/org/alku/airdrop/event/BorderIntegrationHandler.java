package org.alku.airdrop.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.alku.airdrop.Airdrop;
import org.alku.airdrop.data.AirdropSavedData;

@EventBusSubscriber(modid = Airdrop.MODID)
public class BorderIntegrationHandler {

    private static final double DEFAULT_BORDER_SIZE = 6.0E7D;
    private static boolean enabled = true;

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        if (!enabled) return;

        if (event.getLevel() instanceof ServerLevel level) {
            updateAirdropRangeFromBorder(level);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!enabled) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            WorldBorder border = level.getWorldBorder();

            if (border.getSize() < DEFAULT_BORDER_SIZE) {
                updateAirdropRangeFromBorder(level);
            }
        }
    }

    public static void updateAirdropRangeFromBorder(ServerLevel level) {
        WorldBorder border = level.getWorldBorder();

        if (border.getSize() >= DEFAULT_BORDER_SIZE) {
            AirdropSavedData data = AirdropSavedData.get(level);
            if (data.hasRange()) {
                data.clearRange();
            }
            return;
        }

        double centerX = border.getCenterX();
        double centerZ = border.getCenterZ();
        double halfSize = border.getSize() / 2.0;

        double minX = centerX - halfSize;
        double maxX = centerX + halfSize;
        double minZ = centerZ - halfSize;
        double maxZ = centerZ + halfSize;

        AABB area = new AABB(minX, 0, minZ, maxX, 256, maxZ);

        AirdropSavedData data = AirdropSavedData.get(level);
        data.setRange(area);
    }

    public static double[] getAirdropRange(ServerLevel level) {
        WorldBorder border = level.getWorldBorder();

        if (border.getSize() >= DEFAULT_BORDER_SIZE) {
            AirdropSavedData data = AirdropSavedData.get(level);
            if (data.hasRange()) {
                return data.getRange();
            }
            return null;
        }

        double centerX = border.getCenterX();
        double centerZ = border.getCenterZ();
        double halfSize = border.getSize() / 2.0;

        return new double[]{
                centerX - halfSize,
                centerZ - halfSize,
                centerX + halfSize,
                centerZ + halfSize
        };
    }
}
