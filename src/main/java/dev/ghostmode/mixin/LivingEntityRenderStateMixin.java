package dev.ghostmode.mixin;

import dev.ghostmode.GhostRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements GhostRenderState {
    @Unique private boolean ghostmode$ghost;

    @Override public boolean ghostmode$isGhost() { return ghostmode$ghost; }
    @Override public void ghostmode$setGhost(boolean ghost) { this.ghostmode$ghost = ghost; }
}
