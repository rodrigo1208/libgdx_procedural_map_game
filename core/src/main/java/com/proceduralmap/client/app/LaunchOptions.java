package com.proceduralmap.client.app;

import java.util.Optional;

public record LaunchOptions(String initialSeed) {
    public static LaunchOptions defaults() {
        return new LaunchOptions(null);
    }

    public Optional<String> requestedSeed() {
        return Optional.ofNullable(initialSeed).map(String::strip).filter(seed -> !seed.isEmpty());
    }
}
