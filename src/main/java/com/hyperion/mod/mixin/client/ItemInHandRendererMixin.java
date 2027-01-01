package com.hyperion.mod.mixin.client;

import com.hyperion.mod.HyperionItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the Hyperion steady in your hand:
 * - after a right-click "use", vanilla lowers and re-raises the held item.
 *   Skipped only for the Wither Impact right-click;
 * - after switching to an item, vanilla raises it from below while its "just
 *   swapped" timer runs. Skipped when the item is the Hyperion.
 * Everything else (other items, rowing a boat, etc.) is untouched.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private ItemStack mainHandItem;
    @Shadow private float mainHandHeight;
    @Shadow private float oMainHandHeight;

    @Inject(method = "itemUsed", at = @At("HEAD"), cancellable = true)
    private void hyperion$skipReequipDip(InteractionHand hand, CallbackInfo ci) {
        if (HyperionItem.suppressNextReequip) {
            HyperionItem.suppressNextReequip = false;
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hyperion$noEquipDip(CallbackInfo ci) {
        LocalPlayer player = this.minecraft.player;
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof HyperionItem) || player.isHandsBusy()) return;
        this.mainHandItem = held;
        this.mainHandHeight = 1.0f;
        this.oMainHandHeight = 1.0f;
    }
}
