package com.proceduralmap.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.proceduralmap.client.input.KeyboardActionSource;
import com.proceduralmap.client.input.MenuToggleKey;
import com.proceduralmap.client.render.SceneRenderer;
import com.proceduralmap.client.session.FixedStepClock;
import com.proceduralmap.client.session.LevelLoader;
import com.proceduralmap.client.session.PlaySession;
import com.proceduralmap.client.session.RandomSeeds;
import com.proceduralmap.client.ui.MenuListener;
import com.proceduralmap.client.ui.MenuStatus;
import com.proceduralmap.client.ui.TimeFormat;
import com.proceduralmap.client.ui.UiLayer;
import com.proceduralmap.client.ui.UiText;
import com.proceduralmap.engine.game.Game;
import com.proceduralmap.engine.physics.PhysicsConstants;

public final class PlayScreen extends ScreenAdapter implements MenuListener, LevelLoader.Listener {
    private static final String FALLBACK_SEED = "0";

    private final SceneRenderer scene = new SceneRenderer();
    private final UiLayer ui = new UiLayer(this);
    private final PlaySession session = new PlaySession(new KeyboardActionSource());
    private final LevelLoader loader = new LevelLoader(this);
    private final FixedStepClock clock = new FixedStepClock(PhysicsConstants.FPS);
    private String levelInfo = "";
    private String loadError;

    public PlayScreen(String initialSeed) {
        requestLevel(initialSeed);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new MenuToggleKey(ui::toggleMenu), ui.inputProcessor()));
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        simulate(delta);
        scene.render(session);
        updateMessage();
        if (ui.isMenuOpen()) {
            ui.refreshMenu(menuStatus());
        }
        ui.draw(delta);
    }

    @Override
    public void resize(int width, int height) {
        scene.resize(width, height);
        ui.resize(width, height);
    }

    @Override
    public void dispose() {
        loader.dispose();
        scene.dispose();
        ui.dispose();
    }

    @Override
    public void onLevelReady(Game game, long elapsedMillis) {
        session.begin(game);
        scene.showLevel(game.level());
        levelInfo = UiText.levelInfo(elapsedMillis, game.level().attempts());
        ui.setSeedText(game.seed());
        clock.reset();
    }

    @Override
    public void onLevelFailed(String seed, String reason) {
        loadError = reason;
    }

    @Override
    public void onGenerateSeed(String seed) {
        ui.closeMenu();
        requestLevel(seed);
    }

    @Override
    public void onRestart() {
        ui.closeMenu();
        loadError = null;
        session.restart();
    }

    @Override
    public void onRandomSeed() {
        ui.closeMenu();
        requestLevel(RandomSeeds.next());
    }

    @Override
    public void onToggleDemo() {
        ui.closeMenu();
        loadError = null;
        session.toggleDemo();
    }

    @Override
    public void onQuit() {
        Gdx.app.exit();
    }

    private void requestLevel(String seed) {
        String normalized = seed == null ? "" : seed.strip();
        loadError = null;
        loader.load(normalized.isEmpty() ? FALLBACK_SEED : normalized);
    }

    private void simulate(float delta) {
        if (!canSimulate()) {
            clock.reset();
            return;
        }
        int steps = clock.advance(delta);
        for (int i = 0; i < steps; i++) {
            session.tick();
        }
    }

    private boolean canSimulate() {
        return session.isActive() && !loader.isLoading() && !ui.isMenuOpen();
    }

    private void updateMessage() {
        if (loader.isLoading()) {
            ui.showMessage(UiText.GENERATING);
        } else if (loadError != null) {
            ui.showMessage(UiText.generationFailed(loadError));
        } else if (session.isWon()) {
            ui.showMessage(UiText.victory(TimeFormat.ofFrames(session.game().frame()), session.isDemoActive()));
        } else {
            ui.hideMessage();
        }
    }

    private MenuStatus menuStatus() {
        if (!session.isActive()) {
            return MenuStatus.empty();
        }
        Game game = session.game();
        return new MenuStatus(game.seed(), game.frame(), session.isDemoActive(), levelInfo);
    }
}
