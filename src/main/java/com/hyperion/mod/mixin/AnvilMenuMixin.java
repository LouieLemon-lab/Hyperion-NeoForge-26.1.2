package com.hyperion.mod.mixin;

import com.hyperion.mod.HyperionItem;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Anvils let creative-mode players put any enchantment on any item.
 * For the Hyperion, turn that bypass off so only enchantments the sword
 * supports (the vanilla sword set) can be applied, in creative or survival.
 *
 * NeoForge moves the anvil logic into createResultInternal and checks
 * Abilities.instabuild there (vanilla checks Player.hasInfiniteMaterials).
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @Redirect(
        method = "createResultInternal",
        at = @At(value = "FIELD",
                 target = "Lnet/minecraft/world/entity/player/Abilities;instabuild:Z",
                 opcode = org.objectweb.asm.Opcodes.GETFIELD,
                 ordinal = 0))
    private boolean hyperion$noCreativeEnchantBypass(Abilities abilities) {
        if (((AnvilMenu) (Object) this).getSlot(0).getItem().getItem() instanceof HyperionItem) {
            return false;
        }
        return abilities.instabuild;
    }
}
