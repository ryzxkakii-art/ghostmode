package dev.ghostmode;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class GhostConfigScreen extends Screen {
    private static final int[] TIMES = {5, 10, 15, 30, 60};
    private final Screen parent;

    public GhostConfigScreen(Screen parent) {
        super(Component.literal("Ghost Mode"));
        this.parent = parent;
    }

    private static int nextTime(int cur) {
        for (int i = 0; i < TIMES.length; i++) if (TIMES[i] == cur) return TIMES[(i + 1) % TIMES.length];
        return TIMES[0];
    }

    /** 10, 20, 30 ... 100, danach wieder 10. */
    private static int nextOpacity(int cur) {
        if (cur >= 100) return 10;
        return ((cur / 10) + 1) * 10;
    }

    private static Component toggleLabel() { return Component.literal("Ghost Mode: " + (GhostConfig.enabled ? "AN" : "AUS")); }
    private static Component timeLabel() { return Component.literal("Kampf-Dauer: " + GhostConfig.combatSeconds + "s"); }
    private static Component opacityLabel() { return Component.literal("Geister-Deckkraft: " + GhostConfig.ghostOpacity + "% (max 100%)"); }
    private static Component armorLabel() { return Component.literal("Ruestung bei Geistern: " + (GhostConfig.hideArmor ? "Versteckt" : "Normal")); }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 4;

        this.addRenderableOnly(new StringWidget(cx - 100, y - 30, 200, 12, Component.literal("Ghost Mode - Version 3"), this.font));

        this.addRenderableWidget(Button.builder(toggleLabel(), b -> {
            GhostConfig.enabled = !GhostConfig.enabled;
            b.setMessage(toggleLabel()); GhostConfig.save();
        }).bounds(cx - 100, y, 200, 20).build());

        this.addRenderableWidget(Button.builder(timeLabel(), b -> {
            GhostConfig.combatSeconds = nextTime(GhostConfig.combatSeconds);
            b.setMessage(timeLabel()); GhostConfig.save();
        }).bounds(cx - 100, y + 26, 200, 20).build());

        this.addRenderableWidget(Button.builder(opacityLabel(), b -> {
            GhostConfig.ghostOpacity = nextOpacity(GhostConfig.ghostOpacity);
            b.setMessage(opacityLabel()); GhostConfig.save();
        }).bounds(cx - 100, y + 52, 200, 20).build());

        this.addRenderableWidget(Button.builder(armorLabel(), b -> {
            GhostConfig.hideArmor = !GhostConfig.hideArmor;
            b.setMessage(armorLabel()); GhostConfig.save();
        }).bounds(cx - 100, y + 78, 200, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 100, this.height - 40, 200, 20).build());
    }

    @Override
    public void onClose() {
        GhostConfig.save();
        try {
            Object target = this.minecraft;
            Method m = findSetScreen(target.getClass());
            if (m == null) {
                for (Field f : target.getClass().getDeclaredFields()) {
                    Method mm = findSetScreen(f.getType());
                    if (mm != null) {
                        f.setAccessible(true);
                        Object inner = f.get(target);
                        if (inner != null) { target = inner; m = mm; break; }
                    }
                }
            }
            if (m != null) {
                m.setAccessible(true);
                m.invoke(target, parent);
                return;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
        super.onClose();
    }

    private static Method findSetScreen(Class<?> c) {
        for (Method m : c.getMethods()) {
            if (m.getName().equals("setScreen") && m.getParameterCount() == 1
                    && m.getParameterTypes()[0].isAssignableFrom(Screen.class)) {
                return m;
            }
        }
        return null;
    }
}
