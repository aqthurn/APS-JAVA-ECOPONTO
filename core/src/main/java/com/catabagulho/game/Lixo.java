package com.catabagulho.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;


public class Lixo {

    private static final float TAMANHO = 80f;

    private final TextureRegion sprite;
    private final int tipo;
    private final Rectangle bounds;
    private final float faseBalanco;

    private float tempo;
    private float rotacao;

    public Lixo(TextureRegion sprite, int tipo, float x, float y) {
        this.sprite = sprite;
        this.tipo = tipo;
        this.bounds = new Rectangle(x, y, TAMANHO, TAMANHO);
        this.faseBalanco = MathUtils.random(MathUtils.PI2);
    }

    public void cair(float velocidade, float delta) {
        tempo += delta;
        bounds.y -= velocidade * delta;
        rotacao = MathUtils.sin(tempo * 3f + faseBalanco) * 8f;
    }

    public boolean foiColetado(Rectangle cesta) {
        return bounds.overlaps(cesta);
    }

    public boolean caiuNoChao() {
        return bounds.y + bounds.height < 0;
    }

    public void desenharHalo(ShapeRenderer shape, float pulso) {
        Color c = Tipo.cor(tipo);
        float cx = bounds.x + bounds.width / 2f;
        float cy = bounds.y + bounds.height / 2f;
        shape.setColor(c.r, c.g, c.b, 0.55f);
        shape.circle(cx, cy, bounds.width * 0.62f * pulso);
    }

    public void desenhar(SpriteBatch batch) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, bounds.x, bounds.y,
            bounds.width / 2f, bounds.height / 2f,
            bounds.width, bounds.height, 1f, 1f, rotacao);
    }

    public int getTipo() {
        return tipo;
    }

    public float getX() {
        return bounds.x;
    }

    public float getY() {
        return bounds.y;
    }
}
