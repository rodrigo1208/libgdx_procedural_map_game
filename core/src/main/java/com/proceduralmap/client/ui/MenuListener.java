package com.proceduralmap.client.ui;

public interface MenuListener {
    void onGenerateSeed(String seed);

    void onRestart();

    void onRandomSeed();

    void onToggleDemo();

    void onQuit();
}
