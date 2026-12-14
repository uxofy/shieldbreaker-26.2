package com.shieldswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int NONE = 0, TOGGLE = 1, MENU = 2;
    private int rebinding = NONE;
    private Button enabledBtn, serversBtn, toggleKeyBtn, menuKeyBtn;

    public MenuScreen() {
        super(Component.literal("Shield Swap"));
    }

    @Override
    protected void init() {
        Cfg cfg = Cfg.get();
        int w = 220, x = this.width / 2 - w / 2, y = this.height / 4, step = 24;

        addRenderableWidget(new StringWidget(x, y - 22, w, 14,
                Component.literal("Shield Swap  (Breach 4 + Unbreaking 3)"), this.font).alignCenter());

        enabledBtn = addRenderableWidget(Button.builder(label("Enabled", cfg.enabled), b -> {
            cfg.enabled = !cfg.enabled;
            refresh();
        }).bounds(x, y, w, 20).build());

        serversBtn = addRenderableWidget(Button.builder(label("Work on servers", cfg.allowOnServers), b -> {
            cfg.allowOnServers = !cfg.allowOnServers;
            refresh();
        }).bounds(x, y + step, w, 20).build());

        toggleKeyBtn = addRenderableWidget(Button.builder(keyLabel("Toggle key", cfg.toggleKey, TOGGLE), b -> {
            rebinding = TOGGLE;
            refresh();
        }).bounds(x, y + step * 2, w, 20).build());

        menuKeyBtn = addRenderableWidget(Button.builder(keyLabel("Menu key", cfg.menuKey, MENU), b -> {
            rebinding = MENU;
            refresh();
        }).bounds(x, y + step * 3, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, y + step * 5, w, 20).build());
    }

    private void refresh() {
        Cfg cfg = Cfg.get();
        enabledBtn.setMessage(label("Enabled", cfg.enabled));
        serversBtn.setMessage(label("Work on servers", cfg.allowOnServers));
        toggleKeyBtn.setMessage(keyLabel("Toggle key", cfg.toggleKey, TOGGLE));
        menuKeyBtn.setMessage(keyLabel("Menu key", cfg.menuKey, MENU));
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    private Component keyLabel(String name, int code, int slot) {
        if (rebinding == slot) return Component.literal(name + ": > press a key <");
        String key = code <= 0 ? "None"
                : InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
        return Component.literal(name + ": " + key);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (rebinding != NONE) {
            int code = event.key() == 256 ? -1 : event.key(); // Esc = unbind
            if (rebinding == TOGGLE) Cfg.get().toggleKey = code;
            else Cfg.get().menuKey = code;
            rebinding = NONE;
            refresh();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Cfg.save();
        super.onClose();
    }
}
