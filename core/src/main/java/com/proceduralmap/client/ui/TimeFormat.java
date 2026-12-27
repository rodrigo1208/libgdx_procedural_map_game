package com.proceduralmap.client.ui;

import com.proceduralmap.engine.physics.PhysicsConstants;
import java.util.Locale;

public final class TimeFormat {
    private static final int SECONDS_PER_MINUTE = 60;

    private TimeFormat() {
    }

    public static String ofFrames(int frames) {
        double seconds = (double) frames / PhysicsConstants.FPS;
        int minutes = (int) Math.floor(seconds / SECONDS_PER_MINUTE);
        return String.format(Locale.ROOT, "%02d:%05.2f", minutes, seconds - minutes * SECONDS_PER_MINUTE);
    }
}
