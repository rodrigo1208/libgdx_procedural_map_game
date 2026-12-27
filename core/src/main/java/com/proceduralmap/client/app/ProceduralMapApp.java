package com.proceduralmap.client.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.proceduralmap.client.screen.PlayScreen;
import com.proceduralmap.client.session.RandomSeeds;

public final class ProceduralMapApp extends Game {
    public static final String TITLE = "Procedural Metroid Game";

    private final LaunchOptions options;

    public ProceduralMapApp(LaunchOptions options) {
        this.options = options;
    }

    @Override
    public void create() {
        setScreen(new PlayScreen(options.requestedSeed().orElseGet(RandomSeeds::next)));
    }

    @Override
    public void dispose() {
        Screen current = getScreen();
        super.dispose();
        if (current != null) {
            current.dispose();
        }
    }
}
