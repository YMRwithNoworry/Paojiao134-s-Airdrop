package org.alku.airdrop;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.alku.airdrop.command.AirdropCommand;
import org.alku.airdrop.entity.AirdropEntity;
import org.alku.airdrop.entity.AirdropRenderer;
import org.alku.airdrop.event.BorderIntegrationHandler;
import org.alku.airdrop.event.CommonEvents;
import org.alku.airdrop.item.DisposableFlareGunItem;
import org.alku.airdrop.item.FlareGunItem;
import org.alku.airdrop.item.RangeLimiterItem;
import org.alku.airdrop.item.SignalDecoyItem;
import org.alku.airdrop.network.NetworkHandler;
import org.slf4j.Logger;

@Mod(Airdrop.MODID)
public class Airdrop {
    public static final String MODID = "airdrop";
    public static final Logger LOGGER = LogUtils.getLogger();

    // Deferred registers (NeoForge uses vanilla registry keys)
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Items
    public static final DeferredItem<Item> FLARE_GUN = ITEMS.register("flare_gun", FlareGunItem::new);
    public static final DeferredItem<Item> DISPOSABLE_FLARE_GUN = ITEMS.register("disposable_flare_gun",
            DisposableFlareGunItem::new);
    public static final DeferredItem<Item> RANGE_LIMITER = ITEMS.register("range_limiter", RangeLimiterItem::new);
    public static final DeferredItem<Item> SIGNAL_DECOY = ITEMS.register("signal_decoy", SignalDecoyItem::new);

    // Entity
    public static final DeferredHolder<EntityType<?>, EntityType<AirdropEntity>> AIRDROP_ENTITY = ENTITIES.register(
            "airdrop",
            () -> EntityType.Builder.<AirdropEntity>of(AirdropEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(10)
                    .build("airdrop"));

    // Creative Tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AIRDROP_TAB = TABS.register("airdrop_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(FLARE_GUN.get()))
                    .title(Component.translatable("itemGroup.airdrop"))
                    .displayItems((params, output) -> {
                        output.accept(FLARE_GUN.get());
                        output.accept(DISPOSABLE_FLARE_GUN.get());
                        output.accept(SIGNAL_DECOY.get());
                        output.accept(RANGE_LIMITER.get());
                    })
                    .build());

    public Airdrop(IEventBus modEventBus, net.neoforged.fml.ModContainer modContainer) {
        ITEMS.register(modEventBus);
        ENTITIES.register(modEventBus);
        TABS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerPayloads);

        // Game-play events live on the game (NeoForge) event bus
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(CommonEvents.class);
        NeoForge.EVENT_BUS.register(BorderIntegrationHandler.class);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Network registration now happens in registerPayloads via RegisterPayloadHandlersEvent.
        // Kept for any future common setup logic.
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        NetworkHandler.register(event);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        AirdropCommand.register(event.getDispatcher());
    }

    /**
     * Client-only renderer registration, isolated on the MOD bus and the CLIENT dist.
     */
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class ClientSetup {
        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(AIRDROP_ENTITY.get(), AirdropRenderer::new);
        }
    }
}
