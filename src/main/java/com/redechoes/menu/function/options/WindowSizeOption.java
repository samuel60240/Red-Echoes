package com.redechoes.menu.function.options;

import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.jme3.system.lwjgl.LwjglWindow;
import com.redechoes.options.Setting;
import com.redechoes.options.SettingsObserver;
import lombok.Getter;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class WindowSizeOption implements SettingsObserver {
    private String keyWidth;
    private String keyHeight;
    private final SimpleApplication app;
    private final AppSettings settings;
    @Getter
    private int width;
    @Getter
    private int height;

    public WindowSizeOption(SimpleApplication app, AppSettings settings, String keyWidth, String keyHeight, int width, int height) {
        this.app = app;
        this.settings = settings;
        this.keyWidth = keyWidth;
        this.keyHeight = keyHeight;
        this.width = width;
        this.height = height;
    }


    @Override
    public void update(List<Setting<?>> changed) {
        boolean touched = false;
        for (var el : changed) {
            if (el.getKey().equals(keyWidth))  { width  = (int) el.getValue(); touched = true; }
            if (el.getKey().equals(keyHeight)) { height = (int) el.getValue(); touched = true; }
        }
        if (!touched || (width == settings.getWidth() && height == settings.getHeight())) {
            return; // ничего не изменилось, лишний restart не нужен
        }

        final int w = width, h = height;
        app.enqueue(() -> {
            long window = ((LwjglWindow) app.getContext()).getWindowHandle();
            GLFW.glfwSetWindowSize(window, w, h);
            settings.setResolution(w, h);
        });
    }
}
