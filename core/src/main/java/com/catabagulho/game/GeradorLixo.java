package com.catabagulho.game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.Random;


public class GeradorLixo {

    private final Texture spriteSheet;
    private final ArrayList<TextureRegion> sprites = new ArrayList<>();
    private final ArrayList<Integer> tipos = new ArrayList<>();
    private final Random random = new Random();

    private static final int COLUNAS = 11;
    private static final int LINHAS = 3;

    private static final int[] TIPO_POR_INDICE = {
        0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1,
        1, 0, 1, 1, 1, 1, 0, 2, 2, 2, 2,
        2, 2, 2, 2, 2, 2, 2, 1, 1, 0, 2
    };

    public GeradorLixo() {
        spriteSheet = new Texture("lixos.png");
        spriteSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        int largura = spriteSheet.getWidth() / COLUNAS;
        int altura = spriteSheet.getHeight() / LINHAS;
        TextureRegion[][] grid = TextureRegion.split(spriteSheet, largura, altura);

        int indice = 0;
        for (int r = 0; r < LINHAS; r++) {
            for (int c = 0; c < COLUNAS; c++) {
                sprites.add(grid[r][c]);
                tipos.add(TIPO_POR_INDICE[indice]);
                indice++;
            }
        }
    }

    public Lixo gerarLixo(float x, float y) {
        int i = random.nextInt(sprites.size());
        return new Lixo(sprites.get(i), tipos.get(i), x, y);
    }

    public void dispose() {
        spriteSheet.dispose();
    }
}
