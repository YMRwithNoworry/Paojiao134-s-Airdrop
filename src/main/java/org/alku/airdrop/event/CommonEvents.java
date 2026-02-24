package org.alku.airdrop.event;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.alku.airdrop.Airdrop;
import org.alku.airdrop.data.AirdropSavedData;
import org.alku.airdrop.entity.AirdropEntity;
import org.alku.airdrop.command.AirdropCommand;

@Mod.EventBusSubscriber(modid = Airdrop.MODID)
public class CommonEvents {

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        Player player = event.getEntity();
        if (player.level().isClientSide)
            return;

        if (player.getPersistentData().contains("EditingAirdropPool")) {
            String poolName = player.getPersistentData().getString("EditingAirdropPool");
            if (event.getContainer() instanceof ChestMenu chestMenu) {
                NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
                for (int i = 0; i < 27; i++) {
                    items.set(i, chestMenu.getSlot(i).getItem().copy());
                }
                AirdropSavedData.get((ServerLevel) player.level()).savePool(poolName, items);
                player.sendSystemMessage(Component.literal("§a[System] Pool '" + poolName + "' saved."));
            }
            player.getPersistentData().remove("EditingAirdropPool");
        }

        if (event.getContainer() instanceof ChestMenu chestMenu) {
            if (chestMenu.getContainer() instanceof AirdropEntity airdrop) {
                if (airdrop.isEmpty() && airdrop.isAlive()) {
                    airdrop.discard();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide)
            return;

        ServerLevel level = (ServerLevel) event.level;
        if (level.getGameTime() % 5 != 0)
            return;

        AirdropSavedData data = AirdropSavedData.get(level);
        long day = level.getDayTime() / 24000;
        int timeOfDay = (int) (level.getDayTime() % 24000);

        data.getSchedules().forEach((name, s) -> {
            if (Math.abs(timeOfDay - s.timeOfDay) < 100 && s.lastTriggeredDay < day) {
                s.lastTriggeredDay = day;
                data.setDirty();

                if (level.random.nextDouble() < s.chance) {
                    Airdrop.LOGGER.info("Triggering scheduled airdrop: {}", name);
                    AirdropCommand.spawnRandomAirdrop(level, level.getServer().createCommandSourceStack());
                }
            }
        });

        AirdropNavigator.updateNavigation(level);
    }
}
