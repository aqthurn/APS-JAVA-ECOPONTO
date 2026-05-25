package com.catabagulho.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

// indicador de tipo da lixeira e os coracoes de vida

public class Hud {

    private static final int VIDAS_MAX = 3;

    private final BitmapFont fonte;
    private final ShapeRenderer shape;
    private final SpriteBatch batch;

    public Hud(BitmapFont fonte, ShapeRenderer shape, SpriteBatch batch) {
        this.fonte = fonte;
        this.shape = shape;
        this.batch = batch;
    }

    public void desenhar(int W, int H, int pontos, int nivel, int tipoCesta, int vidas, float tempoGlobal) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Color c = Tipo.cor(tipoCesta);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.45f);
        shape.rect(16, H - 70, 320, 54);
        shape.rect(16, H - 132, 360, 50);
        shape.setColor(c.r, c.g, c.b, 1f);
        shape.rect(28, H - 122, 30, 30);
        shape.end();

        batch.begin();
        fonte.setColor(Color.WHITE);
        fonte.draw(batch, "PONTOS  " + pontos, 32, H - 30);

        fonte.getData().setScale(1.1f);
        fonte.setColor(0.5f, 0.9f, 1f, 1f);
        fonte.draw(batch, "NIVEL " + nivel, 200, H - 32);

        fonte.getData().setScale(1.4f);
        fonte.setColor(Color.WHITE);
        fonte.draw(batch, Tipo.nome(tipoCesta), 70, H - 95);

        fonte.getData().setScale(1f);
        fonte.setColor(0.8f, 0.8f, 0.85f, 1f);
        fonte.draw(batch, "[1] [2] [3] troca   [A] [D] move", 32, H - 150);

        fonte.getData().setScale(2f);
        fonte.setColor(Color.WHITE);
        batch.end();

        desenharCoracoes(W, vidas, tempoGlobal);
    }

    private void desenharCoracoes(int W, int vidas, float tempoGlobal) {
        float tam = 22f;
        float esp = 52f;
        float baseX = W - 60;
        float baseY = 658;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < VIDAS_MAX; i++) {
            float cx = baseX - i * esp;
            boolean cheio = i < vidas;
            float esc = cheio ? 1f + 0.08f * MathUtils.sin(tempoGlobal * 4f + i) : 1f;
            float s = tam * esc;

            coracao(cx, baseY, s * 1.18f, 0.12f, 0.10f, 0.12f);
            if (cheio) coracao(cx, baseY, s, 0.93f, 0.22f, 0.32f);
            else coracao(cx, baseY, s, 0.28f, 0.28f, 0.32f);

            if (cheio) {
                shape.setColor(1f, 1f, 1f, 0.45f);
                shape.circle(cx - s * 0.32f, baseY + s * 0.45f, s * 0.18f);
            }
        }
        shape.end();
    }

    private void coracao(float cx, float cy, float s, float r, float g, float b) {
        shape.setColor(r, g, b, 1f);
        int passos = 28;
        float escala = s / 16f;
        float ax = 0, ay = 0;
        for (int i = 0; i <= passos; i++) {
            float t = (float) (Math.PI * 2 * i / passos);
            float px = 16f * (float) Math.pow(Math.sin(t), 3);
            float py = 13f * (float) Math.cos(t)
                - 5f * (float) Math.cos(2 * t)
                - 2f * (float) Math.cos(3 * t)
                - (float) Math.cos(4 * t);
            float x = cx + px * escala;
            float y = cy + py * escala;
            if (i > 0) shape.triangle(cx, cy, ax, ay, x, y);
            ax = x;
            ay = y;
        }
    }
}
