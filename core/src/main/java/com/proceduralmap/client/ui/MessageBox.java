package com.proceduralmap.client.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

final class MessageBox extends Table {
    private final Label text;

    MessageBox(Skin skin) {
        super(skin);
        this.text = new Label("", skin);
        text.setAlignment(Align.center);
        setBackground(UiSkinFactory.PANEL);
        setTouchable(Touchable.disabled);
        add(text);
        setVisible(false);
    }

    void show(String message) {
        if (!text.textEquals(message)) {
            text.setText(message);
        }
        setVisible(true);
    }

    void hide() {
        setVisible(false);
    }
}
