package com.proceduralmap.client.ui;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public final class UiLayer implements Disposable {
    private static final int REFERENCE_HEIGHT = 540;

    private final Skin skin = UiSkinFactory.create();
    private final ScreenViewport viewport = new ScreenViewport();
    private final Stage stage = new Stage(viewport);
    private final MenuPanel menu;
    private final MessageBox message;

    public UiLayer(MenuListener listener) {
        this.menu = new MenuPanel(skin, listener);
        this.message = new MessageBox(skin);
        menu.setVisible(false);
        stage.addActor(centered(message));
        stage.addActor(centered(menu));
    }

    public InputProcessor inputProcessor() {
        return stage;
    }

    public boolean isMenuOpen() {
        return menu.isVisible();
    }

    public void toggleMenu() {
        if (isMenuOpen()) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    public void openMenu() {
        menu.setVisible(true);
        stage.setKeyboardFocus(null);
    }

    public void closeMenu() {
        menu.setVisible(false);
        stage.unfocusAll();
    }

    public void refreshMenu(MenuStatus status) {
        menu.refresh(status);
    }

    public void setSeedText(String seed) {
        menu.setSeedText(seed);
    }

    public void showMessage(String text) {
        message.show(text);
    }

    public void hideMessage() {
        message.hide();
    }

    public void resize(int width, int height) {
        int scale = Math.max(1, height / REFERENCE_HEIGHT);
        viewport.setUnitsPerPixel(1f / scale);
        viewport.update(width, height, true);
    }

    public void draw(float delta) {
        viewport.apply();
        stage.act(delta);
        stage.draw();
    }

    private static Table centered(Actor actor) {
        Table root = new Table();
        root.setFillParent(true);
        root.add(actor);
        return root;
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
