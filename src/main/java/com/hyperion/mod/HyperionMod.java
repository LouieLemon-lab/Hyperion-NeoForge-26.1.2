package com.hyperion.mod;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(HyperionMod.MOD_ID)
public class HyperionMod {
    public static final String MOD_ID = "hyperion";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredItem<HyperionItem> HYPERION_ITEM =
        ITEMS.registerItem("hyperion", HyperionItem::new);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HYPERION_TAB =
        TABS.register("hyperion_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.literal("Hyperion"))
            .icon(() -> new ItemStack(HYPERION_ITEM.get()))
            .displayItems((params, output) -> output.accept(new ItemStack(HYPERION_ITEM.get())))
            .build());

    public HyperionMod(IEventBus modBus, ModContainer container) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        HyperionRecipe.register();
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) ->
            HyperionEvents.tickFallProtection(event.getServer()));
        // Test flag (-Dhyperion.mixinAudit=true): apply every mixin at server start,
        // so a mixin that no longer matches NeoForge's code fails straight away.
        if (Boolean.getBoolean("hyperion.mixinAudit")) {
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent event) -> {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                LOGGER.info("Hyperion mixin audit finished");
            });
        }
        // Test flag (-Dhyperion.selfTest=true): run the teleport self-test on the test server.
        if (Boolean.getBoolean("hyperion.selfTest")) {
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent event) ->
                HyperionSelfTest.run(event.getServer()));
        }
        LOGGER.info("Hyperion mod loaded!");
    }
}
