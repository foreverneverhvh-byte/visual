package dev.nitrofps;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.CloudStatus;
import net.minecraft.server.level.ParticleStatus;

/** Lightweight client settings screen opened with Right Shift. */
public final class NitroMenuScreen extends Screen {
    private static final int PANEL = 0xF014141E;
    private static final int ACCENT = 0xFFFF6B1A;
    private static final int MUTED = 0xFF9A9AAA;

    private Button hudButton;
    private Button cloudsButton;
    private Button particlesButton;
    private Button shadowsButton;
    private Button aoButton;
    private Button presetButton;

    public NitroMenuScreen() {
        super(Component.literal("NitroFPS"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 105;
        int right = width / 2 + 5;
        int top = height / 2 - 65;

        hudButton = addRenderableWidget(Button.builder(labelHud(), b -> {
            NitroFps.setHudVisible(!NitroFps.isHudVisible());
            b.setMessage(labelHud());
        }).bounds(left, top, 100, 20).build());

        cloudsButton = addRenderableWidget(Button.builder(labelClouds(), b -> {
            var option = Minecraft.getInstance().options.cloudStatus();
            option.set(option.get() == CloudStatus.OFF ? CloudStatus.FANCY : CloudStatus.OFF);
            saveAndRefresh(); b.setMessage(labelClouds());
        }).bounds(right, top, 100, 20).build());

        particlesButton = addRenderableWidget(Button.builder(labelParticles(), b -> {
            var option = Minecraft.getInstance().options.particles();
            option.set(option.get() == ParticleStatus.MINIMAL ? ParticleStatus.ALL : ParticleStatus.MINIMAL);
            saveAndRefresh(); b.setMessage(labelParticles());
        }).bounds(left, top + 26, 100, 20).build());

        shadowsButton = addRenderableWidget(Button.builder(labelShadows(), b -> {
            var option = Minecraft.getInstance().options.entityShadows();
            option.set(!option.get()); saveAndRefresh(); b.setMessage(labelShadows());
        }).bounds(right, top + 26, 100, 20).build());

        aoButton = addRenderableWidget(Button.builder(labelAo(), b -> {
            var option = Minecraft.getInstance().options.ambientOcclusion();
            option.set(!option.get()); saveAndRefresh(); b.setMessage(labelAo());
        }).bounds(left, top + 52, 100, 20).build());

        presetButton = addRenderableWidget(Button.builder(labelPreset(), b -> {
            NitroFps.setPreset((NitroFps.getPreset() + 1) % Presets.NAMES.length);
            b.setMessage(labelPreset());
        }).bounds(right, top + 52, 100, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, top + 84, 100, 20).build());
    }

    private static Component labelHud() {
        return Component.literal("HUD: " + onOff(NitroFps.isHudVisible()));
    }
    private static Component labelClouds() {
        return Component.literal("Clouds: " + onOff(Minecraft.getInstance().options.cloudStatus().get() != CloudStatus.OFF));
    }
    private static Component labelParticles() {
        return Component.literal("Particles: " + onOff(Minecraft.getInstance().options.particles().get() != ParticleStatus.MINIMAL));
    }
    private static Component labelShadows() {
        return Component.literal("Shadows: " + onOff(Minecraft.getInstance().options.entityShadows().get()));
    }
    private static Component labelAo() {
        return Component.literal("Smooth light: " + onOff(Minecraft.getInstance().options.ambientOcclusion().get()));
    }
    private static Component labelPreset() {
        return Component.literal("Preset: " + Presets.NAMES[NitroFps.getPreset()]);
    }
    private static String onOff(boolean value) { return value ? "ON" : "OFF"; }

    private static void saveAndRefresh() {
        Minecraft mc = Minecraft.getInstance();
        mc.options.save();
        if (mc.levelRenderer != null) mc.levelRenderer.allChanged();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        int panelWidth = 230;
        int panelHeight = 190;
        int x = width / 2 - panelWidth / 2;
        int y = height / 2 - panelHeight / 2;
        g.fill(x, y, x + panelWidth, y + panelHeight, PANEL);
        g.fill(x, y, x + panelWidth, y + 2, ACCENT);
        g.drawCenteredString(font, "NITROFPS", width / 2, y + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, "Visual settings & performance", width / 2, y + 27, MUTED);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "Right Shift: close menu", width / 2, y + 169, MUTED);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
