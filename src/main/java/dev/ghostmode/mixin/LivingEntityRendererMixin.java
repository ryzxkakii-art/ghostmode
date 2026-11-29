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
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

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

    /** Variante 1: Methode fuer die Modell-Farbe. */
    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true, require = 0)
    private void ghostmode$tint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (((GhostRenderState) state).ghostmode$isGhost()) {
            cir.setReturnValue(GhostConfig.ghostColor());
        }
    }

    /** Variante 2: der feste Vanilla-Wert 0x26FFFFFF (15 %) als Zahl im Code. */
    @ModifyConstant(method = "submit", constant = @Constant(intValue = 654311423), require = 0)
    private int ghostmode$alphaInt(int original) {
        return GhostConfig.ghostColor();
    }

    /** Variante 3: der feste Vanilla-Wert 0.15 als Kommazahl im Code. */
    @ModifyConstant(method = "submit", constant = @Constant(floatValue = 0.15F), require = 0)
    private float ghostmode$alphaFloat(float original) {
        return GhostConfig.ghostOpacity / 100.0F;
    }
}
