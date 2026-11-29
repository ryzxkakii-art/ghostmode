package dev.ghostmode;

/** Wird per Mixin in den Render-State eingebaut, um "ist Geist" pro Entity zu speichern. */
public interface GhostRenderState {
    boolean ghostmode$isGhost();
    void ghostmode$setGhost(boolean ghost);
}
