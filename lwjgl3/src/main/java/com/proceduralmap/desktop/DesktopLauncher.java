package com.proceduralmap.desktop;

import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import com.proceduralmap.client.app.LaunchOptions;
import com.proceduralmap.client.app.ProceduralMapApp;

public final class DesktopLauncher {
    private static final int WINDOWED_WIDTH = 1280;
    private static final int WINDOWED_HEIGHT = 720;

    private DesktopLauncher() {
    }

    public static void main(String[] args) {
        LauncherArguments arguments = LauncherArguments.parse(args);
        new Lwjgl3Application(new ProceduralMapApp(new LaunchOptions(arguments.seed())), configuration(arguments));
    }

    private static Lwjgl3ApplicationConfiguration configuration(LauncherArguments arguments) {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        Graphics.DisplayMode display = Lwjgl3ApplicationConfiguration.getDisplayMode();
        configuration.setTitle(ProceduralMapApp.TITLE);
        configuration.setHdpiMode(HdpiMode.Pixels);
        configuration.useVsync(true);
        configuration.setForegroundFPS(display.refreshRate + 1);
        if (arguments.windowed()) {
            configuration.setWindowedMode(WINDOWED_WIDTH, WINDOWED_HEIGHT);
        } else {
            configuration.setFullscreenMode(display);
        }
        return configuration;
    }
}
