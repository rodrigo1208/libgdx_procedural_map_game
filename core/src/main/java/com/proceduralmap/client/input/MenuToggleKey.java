package com.proceduralmap.client.input;

import com.badlogic.gdx.InputAdapter;

public final class MenuToggleKey extends InputAdapter {
    private final Runnable toggleMenu;

    public MenuToggleKey(Runnable toggleMenu) {
        this.toggleMenu = toggleMenu;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode != KeyBindings.TOGGLE_MENU) {
            return false;
        }
        toggleMenu.run();
        return true;
    }
}
