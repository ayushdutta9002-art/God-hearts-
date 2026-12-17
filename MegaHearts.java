package com.megahearts;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public class MegaHearts implements ModInitializer {
    // 60 hearts = 120 health
    private static final double MAX_HEALTH = 120.0;
    // Without armor you only take 2% of damage (like very high protection)
    private static final float NO_ARMOR_MULTIPLIER = 0.02f;

    @Override
    public void onInitialize() {
        // Keep max health at 60 hearts
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                EntityAttributeInstance attr = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
                if (attr != null && attr.getBaseValue() != MAX_HEALTH) {
                    attr.setBaseValue(MAX_HEALTH);
                    player.setHealth((float) MAX_HEALTH);
                }
            }
        });

        // Damage rules
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof PlayerEntity player)) return true;

            // Void and /kill still work so you never get stuck
            if (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) return true;

            // Any armor piece = immortal
            for (ItemStack stack : player.getArmorItems()) {
                if (!stack.isEmpty()) return false;
            }

            // No armor = take only a tiny fraction of the damage
            float newHealth = player.getHealth() - amount * NO_ARMOR_MULTIPLIER;
            if (newHealth <= 0) return true; // let normal death happen
            player.setHealth(newHealth);
            return false;
        });
    }
}
