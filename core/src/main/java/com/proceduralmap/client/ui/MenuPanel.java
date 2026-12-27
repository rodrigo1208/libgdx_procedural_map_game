package com.proceduralmap.client.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

final class MenuPanel extends Table {
    private static final float SPACING = 8;
    private static final float SECTION_SPACING = 12;
    private static final float RULE_HEIGHT = 2;
    private static final float SEED_FIELD_WIDTH = 200;

    private final Skin skin;
    private final MenuListener listener;
    private final Label seedValue;
    private final Label timeValue;
    private final Label modeValue;
    private final Label levelValue;
    private final TextField seedField;
    private final TextButton demoButton;

    MenuPanel(Skin skin, MenuListener listener) {
        super(skin);
        this.skin = skin;
        this.listener = listener;
        this.seedValue = new Label("", skin);
        this.timeValue = new Label("", skin);
        this.modeValue = new Label("", skin);
        this.levelValue = new Label("", skin);
        this.seedField = new TextField("", skin);
        this.demoButton = button(UiText.START_DEMO, listener::onToggleDemo);

        setBackground(UiSkinFactory.PANEL);
        defaults().left().growX();
        add(new Label(UiText.TITLE, skin)).row();
        add(new Label(UiText.PAUSED_HINT, skin)).padTop(SPACING).row();
        addRule();
        add(statusSection()).row();
        addRule();
        add(seedSection()).row();
        add(actionsSection()).padTop(SPACING).row();
        addRule();
        add(controlsSection()).row();
        add(new Label(UiText.GOAL_HINT, skin)).padTop(SPACING).row();
        add(new Label(UiText.SEED_HINT, skin)).row();
    }

    void refresh(MenuStatus status) {
        setIfChanged(seedValue, status.seed());
        setIfChanged(timeValue, TimeFormat.ofFrames(status.frame()));
        setIfChanged(modeValue, status.demoActive() ? UiText.MODE_DEMO : UiText.MODE_PLAYER);
        setIfChanged(levelValue, status.levelInfo());
        demoButton.setText(status.demoActive() ? UiText.STOP_DEMO : UiText.START_DEMO);
    }

    void setSeedText(String seed) {
        seedField.setText(seed);
    }

    private Table statusSection() {
        Table table = section();
        table.defaults().left().padRight(SECTION_SPACING);
        addStatusRow(table, UiText.SEED_LABEL, seedValue);
        addStatusRow(table, UiText.TIME_LABEL, timeValue);
        addStatusRow(table, UiText.MODE_LABEL, modeValue);
        addStatusRow(table, UiText.LEVEL_LABEL, levelValue);
        return table;
    }

    private static void addStatusRow(Table table, String label, Label value) {
        table.add(label);
        table.add(value).row();
    }

    private Table seedSection() {
        seedField.setTextFieldListener((field, typed) -> {
            if (typed == '\r' || typed == '\n') {
                submitSeed();
            }
        });
        Table row = section();
        row.defaults().padRight(SPACING);
        row.add(UiText.SEED_LABEL + ":");
        row.add(seedField).width(SEED_FIELD_WIDTH);
        row.add(button(UiText.GENERATE, this::submitSeed));
        return row;
    }

    private Table actionsSection() {
        Table row = section();
        row.defaults().padRight(SPACING);
        row.add(button(UiText.RESTART, listener::onRestart));
        row.add(button(UiText.RANDOM_SEED, listener::onRandomSeed));
        row.add(demoButton);
        row.add(button(UiText.QUIT, listener::onQuit));
        return row;
    }

    private Table controlsSection() {
        Table table = section();
        table.defaults().left().padRight(SECTION_SPACING);
        for (String[] control : UiText.CONTROLS) {
            table.add(control[0]);
            table.add(control[1]).row();
        }
        return table;
    }

    private Table section() {
        Table section = new Table(skin);
        section.left();
        return section;
    }

    private void addRule() {
        add(new Image(skin.getDrawable(UiSkinFactory.RULE))).height(RULE_HEIGHT).padTop(SECTION_SPACING).padBottom(SECTION_SPACING).row();
    }

    private void submitSeed() {
        listener.onGenerateSeed(seedField.getText());
    }

    private TextButton button(String text, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }

    private static void setIfChanged(Label label, String text) {
        if (!label.textEquals(text)) {
            label.setText(text);
        }
    }
}
