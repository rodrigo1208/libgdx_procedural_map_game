package com.proceduralmap.desktop;

record LauncherArguments(String seed, boolean windowed) {
    private static final String SEED_PREFIX = "--seed=";
    private static final String WINDOWED_FLAG = "--windowed";

    static LauncherArguments parse(String[] args) {
        String seed = null;
        boolean windowed = false;
        for (String argument : args) {
            if (argument.equals(WINDOWED_FLAG)) {
                windowed = true;
            } else if (argument.startsWith(SEED_PREFIX)) {
                seed = argument.substring(SEED_PREFIX.length());
            } else {
                throw new IllegalArgumentException("Argumento desconhecido: " + argument
                        + ". Use " + SEED_PREFIX + "VALOR e/ou " + WINDOWED_FLAG + ".");
            }
        }
        return new LauncherArguments(seed, windowed);
    }
}
