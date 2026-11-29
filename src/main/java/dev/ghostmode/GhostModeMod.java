package dev.ghostmode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public class GhostModeMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GhostConfig.load();

        // Du schlaegst einen Spieler -> Kampf
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof Player target) {
                CombatTracker.mark(target.getUUID());
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(CombatTracker::tick);
    }
}
