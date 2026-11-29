package dev.ghostmode;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Merkt sich ALLE Spieler, mit denen du gerade im Kampf bist (auch mehrere gleichzeitig). */
public final class CombatTracker {
    private static final Map<UUID, Long> COMBAT = new HashMap<>();
    private static int lastHurtTime = 0;

    public static void mark(UUID id) { COMBAT.put(id, System.currentTimeMillis()); }

    public static boolean inCombat(UUID id) {
        Long t = COMBAT.get(id);
        if (t == null) return false;
        if (System.currentTimeMillis() - t > GhostConfig.combatSeconds * 1000L) {
            COMBAT.remove(id);
            return false;
        }
        return true;
    }

    public static void tick(Minecraft mc) {
        LocalPlayer me = mc.player;
        if (me == null || mc.level == null) { COMBAT.clear(); lastHurtTime = 0; return; }
        if (!me.isAlive()) COMBAT.clear();

        // Neuer Treffer auf dich (hurtTime springt hoch)
        int hurt = me.hurtTime;
        if (hurt > lastHurtTime) {
            Vec3 myPos = me.getBoundingBox().getCenter();
            for (Player p : mc.level.players()) {
                if (p == me || !p.isAlive()) continue;
                double dist = p.distanceTo(me);

                // Nahkampf: schwingt gerade und schaut in deine Richtung -> alle solchen Spieler zaehlen
                if (p.swinging && dist <= 7.0 && looksAt(p, myPos, 0.55)) {
                    mark(p.getUUID());
                    continue;
                }
                // Fernkampf: Bogen/Armbrust/Dreizack wird gerade benutzt und zielt auf dich
                if (p.isUsingItem() && dist <= 40.0 && looksAt(p, myPos, 0.9)) {
                    mark(p.getUUID());
                }
            }
        }
        lastHurtTime = hurt;
    }

    private static boolean looksAt(Player attacker, Vec3 target, double minDot) {
        Vec3 dir = target.subtract(attacker.getEyePosition());
        if (dir.lengthSqr() < 1.0E-4) return true;
        return attacker.getLookAngle().dot(dir.normalize()) >= minDot;
    }
}
