package com.proceduralmap.client.session;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Disposable;
import com.proceduralmap.engine.game.Game;
import com.proceduralmap.engine.game.GameOptions;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class LevelLoader implements Disposable {
    public interface Listener {
        void onLevelReady(Game game, long elapsedMillis);

        void onLevelFailed(String seed, String reason);
    }

    private final Listener listener;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "level-generator");
        thread.setDaemon(true);
        return thread;
    });
    private boolean loading;

    public LevelLoader(Listener listener) {
        this.listener = listener;
    }

    public boolean isLoading() {
        return loading;
    }

    public void load(String seed) {
        if (loading) {
            return;
        }
        loading = true;
        worker.execute(() -> generate(seed));
    }

    private void generate(String seed) {
        long started = System.nanoTime();
        try {
            Game game = new Game(GameOptions.DEFAULT.withSeed(seed));
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
            Gdx.app.postRunnable(() -> {
                loading = false;
                listener.onLevelReady(game, elapsedMillis);
            });
        } catch (RuntimeException failure) {
            String reason = failure.getMessage() == null ? failure.toString() : failure.getMessage();
            Gdx.app.postRunnable(() -> {
                loading = false;
                listener.onLevelFailed(seed, reason);
            });
        }
    }

    @Override
    public void dispose() {
        worker.shutdownNow();
    }
}
