package com.catabagulho.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;


public class Particulas {

    private final float[][] particulas;
    private final float largura;
    private final float altura;

    public Particulas(int quantidade, float largura, float altura) {
        this.largura = largura;
        this.altura = altura;
        this.particulas = new float[quantidade][4]; // x, y, velocidade, tamanho
        for (float[] p : particulas) {
            p[0] = MathUtils.random(0, largura);
            p[1] = MathUtils.random(0, altura);
            p[2] = MathUtils.random(8f, 25f);
            p[3] = MathUtils.random(1.5f, 3.5f);
        }
    }

    public void atualizar(float delta) {
        for (float[] p : particulas) {
            p[1] += p[2] * delta;
            if (p[1] > altura) {
                p[1] = -5;
                p[0] = MathUtils.random(0, largura);
            }
        }
    }

    public void desenhar(ShapeRenderer shape) {
        for (float[] p : particulas) {
            shape.setColor(1f, 1f, 1f, 0.18f);
            shape.circle(p[0], p[1], p[3]);
        }
    }
}
