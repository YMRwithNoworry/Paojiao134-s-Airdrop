package org.alku.airdrop.event;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.alku.airdrop.Airdrop;
import org.alku.airdrop.entity.AirdropEntity;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AirdropNavigator {
    
    private static final Set<UUID> particlesEnabled = new HashSet<>();
    
    public static void setParticlesEnabled(Player player, boolean enabled) {
        if (enabled) {
            particlesEnabled.add(player.getUUID());
        } else {
            particlesEnabled.remove(player.getUUID());
        }
    }
    
    public static boolean isParticlesEnabled(Player player) {
        return particlesEnabled.contains(player.getUUID());
    }
    
    public static void toggleParticles(Player player) {
        if (isParticlesEnabled(player)) {
            setParticlesEnabled(player, false);
            player.sendSystemMessage(Component.literal("§c[空投导航] 粒子指示已关闭"));
        } else {
            setParticlesEnabled(player, true);
            player.sendSystemMessage(Component.literal("§a[空投导航] 粒子指示已开启"));
        }
    }
    
    public static void updateNavigation(ServerLevel level) {
        AABB searchBox = new AABB(
                level.getWorldBorder().getMinX(), -64, level.getWorldBorder().getMinZ(),
                level.getWorldBorder().getMaxX(), 320, level.getWorldBorder().getMaxZ());

        List<AirdropEntity> activeAirdrops = level.getEntitiesOfClass(AirdropEntity.class, searchBox,
                airdrop -> airdrop.isAlive() && !airdrop.isClaimed());

        if (activeAirdrops.isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player.level() != level) continue;
            
            AirdropEntity nearest = activeAirdrops.stream()
                    .min(Comparator.comparingDouble(a -> a.distanceToSqr(player)))
                    .orElse(null);
            
            if (nearest != null) {
                double distance = Math.sqrt(nearest.distanceToSqr(player));
                String direction = getDirectionToAirdrop(player, nearest);
                
                Component actionBarMsg = Component.literal(
                        String.format("§6§l[空投导航] §e%.0fm §b%s", distance, direction));
                player.sendSystemMessage(actionBarMsg, true);
                
                if (isParticlesEnabled(player)) {
                    spawnDirectionParticles(player, nearest);
                }
            }
        }
    }
    
    private static void spawnDirectionParticles(ServerPlayer player, AirdropEntity airdrop) {
        Vec3 playerPos = player.position().add(0, player.getEyeHeight() / 2, 0);
        Vec3 airdropPos = airdrop.position();
        
        Vec3 direction = airdropPos.subtract(playerPos).normalize();
        double distance = playerPos.distanceTo(airdropPos);
        
        double particleDistance = Math.min(distance, 15.0);
        
        int particleCount = (int) (particleDistance / 1.5);
        for (int i = 1; i <= particleCount; i++) {
            double t = (i * 1.5) / distance;
            if (t > 1) break;
            
            Vec3 particlePos = playerPos.add(direction.scale(i * 1.5));
            
            DustParticleOptions dust = new DustParticleOptions(
                    new Vector3f(1.0f, 0.8f, 0.0f), 1.0f);
            
            ((ServerLevel) player.level()).sendParticles(
                    player,
                    dust,
                    true,
                    particlePos.x, particlePos.y, particlePos.z,
                    1, 0, 0, 0, 0);
        }
        
        DustParticleOptions targetDust = new DustParticleOptions(
                new Vector3f(0.0f, 1.0f, 0.5f), 2.0f);
        
        ((ServerLevel) player.level()).sendParticles(
                player,
                targetDust,
                true,
                airdropPos.x, airdropPos.y + 1, airdropPos.z,
                3, 0.5, 0.5, 0.5, 0);
    }

    private static String getDirectionToAirdrop(Player player, AirdropEntity airdrop) {
        Vec3 playerPos = player.position();
        Vec3 airdropPos = airdrop.position();
        
        double dx = airdropPos.x - playerPos.x;
        double dz = airdropPos.z - playerPos.z;
        
        double targetAngle = Math.toDegrees(Math.atan2(-dx, dz));
        if (targetAngle < 0) targetAngle += 360;
        
        float playerYaw = player.getYHeadRot();
        double yaw = ((playerYaw % 360) + 360) % 360;
        
        double relativeAngle = targetAngle - yaw;
        if (relativeAngle > 180) relativeAngle -= 360;
        if (relativeAngle < -180) relativeAngle += 360;
        
        if (relativeAngle >= -22.5 && relativeAngle < 22.5) {
            return "↑ 前";
        } else if (relativeAngle >= 22.5 && relativeAngle < 67.5) {
            return "↗ 右前";
        } else if (relativeAngle >= 67.5 && relativeAngle < 112.5) {
            return "→ 右";
        } else if (relativeAngle >= 112.5 && relativeAngle < 157.5) {
            return "↘ 右后";
        } else if (relativeAngle >= 157.5 || relativeAngle < -157.5) {
            return "↓ 后";
        } else if (relativeAngle >= -157.5 && relativeAngle < -112.5) {
            return "↙ 左后";
        } else if (relativeAngle >= -112.5 && relativeAngle < -67.5) {
            return "← 左";
        } else {
            return "↖ 左前";
        }
    }
}
