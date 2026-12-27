package com.proceduralmap.client.ui;

public record MenuStatus(String seed, int frame, boolean demoActive, String levelInfo) {
    public static MenuStatus empty() {
        return new MenuStatus("-", 0, false, "");
    }
}
