package com.catabagulho.game;

import com.badlogic.gdx.graphics.Color;


public final class Tipo {

    public static final int RECICLAVEL = 0;
    public static final int REJEITO = 1;
    public static final int ORGANICO = 2;

    public static final int QUANTIDADE = 3;

    private static final Color VERDE  = new Color(0.24f, 0.78f, 0.40f, 1f);
    private static final Color CINZA  = new Color(0.62f, 0.62f, 0.66f, 1f);
    private static final Color MARROM = new Color(0.62f, 0.40f, 0.22f, 1f);

    private Tipo() {
    }

    public static Color cor(int tipo) {
        if (tipo == RECICLAVEL) return VERDE;
        if (tipo == REJEITO) return CINZA;
        return MARROM;
    }

    public static String nome(int tipo) {
        if (tipo == RECICLAVEL) return "RECICLAVEL";
        if (tipo == REJEITO) return "REJEITO";
        return "ORGANICO";
    }
}
