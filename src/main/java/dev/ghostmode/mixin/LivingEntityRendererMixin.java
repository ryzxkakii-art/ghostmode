package dev.ghostmode.mixin;

import dev.ghostmode.CombatTracker;
import dev.ghostmode.GhostConfig;
import dev.ghostmode.GhostRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    /** Entscheidet pro Spieler, ob er ein Geist ist, und schaltet den durchsichtigen Render-Modus ein. */
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void ghostmode$apply(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        boolean ghost = GhostConfig.enabled
                && entity instanceof Player other
                && other != Minecraft.getInstance().player
                && !CombatTracker.inCombat(other.getUUID());

        ((GhostRenderState) state).ghostmode$setGhost(ghost);
        if (ghost) {
            state.isInvisible = true;
            state.isInvisibleToPlayer = false;
        }
    }

    /**
     * Optional: Deckkraft und tuerkisen Farbton der Geister setzen.
     * require = 0 -> falls sich die Methode in 26.2 anders nennt, laeuft die Mod trotzdem
     * (dann mit Standard-Geisterlook von Vanilla).
     */
    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true, require = 0)
    private void ghostmode$tint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (((GhostRenderState) state).ghostmode$isGhost()) {
            cir.setReturnValue(GhostConfig.ghostColor());
        }
    }
}
