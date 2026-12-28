package io.github.term4.cuttlefish.legacy;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** What 1.8's attack did to the attacker. */
public final class Attacks {

    private Attacks() {}

    /** The held item's Knockback level; a modern client leaves enchantments to the server. */
    public static int knockback(LocalPlayer self) {
        var enchantment = self.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.KNOCKBACK);
        return enchantment.map(e -> EnchantmentHelper.getItemEnchantmentLevel(e, self.getMainHandItem())).orElse(0);
    }

    /** A knockback hit: the attacker keeps 0.6 of its run and stops sprinting. */
    public static void slow(LocalPlayer self) {
        self.setDeltaMovement(self.getDeltaMovement().multiply(0.6, 1.0, 0.6));
        self.setSprinting(false);
    }
}
