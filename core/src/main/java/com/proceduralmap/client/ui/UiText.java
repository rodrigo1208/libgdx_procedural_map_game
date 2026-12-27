package com.proceduralmap.client.ui;

public final class UiText {
    static final String TITLE = "PROCEDURAL METROID GAME · v1";
    static final String PAUSED_HINT = "Jogo pausado. F2 volta ao jogo.";
    static final String SEED_LABEL = "Seed";
    static final String TIME_LABEL = "Tempo";
    static final String MODE_LABEL = "Modo";
    static final String LEVEL_LABEL = "Fase";
    static final String MODE_PLAYER = "jogador";
    static final String MODE_DEMO = "DEMO (solver)";
    static final String GENERATE = "Gerar";
    static final String RESTART = "Reiniciar a fase";
    static final String RANDOM_SEED = "Nova seed aleatória";
    static final String START_DEMO = "Demo (solver)";
    static final String STOP_DEMO = "Parar demo";
    static final String QUIT = "Sair do jogo";
    static final String[][] CONTROLS = {
        {"Seta esquerda", "esquerda"},
        {"Seta direita", "direita"},
        {"Espaço / Seta para cima", "pular (de novo no ar = pulo duplo)"},
        {"F2", "abre/fecha este painel"},
    };
    static final String GOAL_HINT = "Vá do ponto A até a porta B.";
    static final String SEED_HINT = "Para abrir direto numa seed: --seed=123";

    public static final String GENERATING = "Gerando fase...";

    private UiText() {
    }

    public static String victory(String time, boolean demo) {
        return "Chegou ao ponto B!\nTempo: " + time + (demo ? " (demo)" : "") + "\nF2: reiniciar / nova seed";
    }

    public static String generationFailed(String reason) {
        return "Erro ao gerar a fase:\n" + reason + "\nF2: escolher outra seed";
    }

    public static String levelInfo(long elapsedMillis, int attempts) {
        return "gerada em " + elapsedMillis + " ms, " + attempts + (attempts > 1 ? " tentativas" : " tentativa");
    }
}
