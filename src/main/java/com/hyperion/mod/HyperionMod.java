package com.hyperion.mod;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(HyperionMod.MOD_ID)
public class HyperionMod {
    public static final String MOD_ID = "hyperion";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<HyperionItem> HYPERION_ITEM =
        ITEMS.registerItem("hyperion", HyperionItem::new);

    public HyperionMod(IEventBus modBus, ModContainer container) {
        ITEMS.register(modBus);
        modBus.addListener(EventPriority.LOWEST, HyperionMod::addToCombatTab);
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

    /** Creative inventory: the last slot of the Combat tab (lowest priority = after other mods' items). */
    private static void addToCombatTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(CreativeModeTabs.COMBAT)) return;
        event.accept(new ItemStack(HYPERION_ITEM.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
}
