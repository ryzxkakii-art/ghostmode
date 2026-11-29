package dev.ghostmode.mixin;

import dev.ghostmode.CombatTracker;
import dev.ghostmode.GhostConfig;
import dev.ghostmode.GhostRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    private static Field[] ghostmode$armorFields;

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

    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true, require = 0)
    private void ghostmode$tint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (((GhostRenderState) state).ghostmode$isGhost()) {
            if (GhostConfig.hideArmor) ghostmode$hideArmor(state);
            cir.setReturnValue(GhostConfig.ghostColor());
        }
    }

    private static void ghostmode$hideArmor(Object state) {
        try {
            if (ghostmode$armorFields == null) {
                List<Field> list = new ArrayList<>();
                for (Class<?> c = state.getClass(); c != null; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        String n = f.getName().toLowerCase();
                        if (f.getType() == ItemStack.class && !Modifier.isStatic(f.getModifiers())
                                && (n.contains("head") || n.contains("chest") || n.contains("legs") || n.contains("feet"))) {
                            f.setAccessible(true);
                            list.add(f);
                        }
                    }
                }
                ghostmode$armorFields = list.toArray(new Field[0]);
            }
            for (Field f : ghostmode$armorFields) f.set(state, ItemStack.EMPTY);
        } catch (Throwable ignored) { }
    }
}
