package com.catabagulho.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;


  //Representa a lixeira controlada pelo jogador.


public class Cesta {

    private final Rectangle bounds;
    private final TextureRegion sprite;
    private final float velocidade = 600f;
    private final float larguraTela;

    private int tipo = Tipo.RECICLAVEL;

    // estado de animacao
    private float pulo;
    private float tremor;
    private boolean tremorAcerto = true;
    private float inclinacao;
    private float xAnterior;

    public Cesta(TextureRegion sprite, float larguraTela) {
        this.sprite = sprite;
        this.larguraTela = larguraTela;
        this.bounds = new Rectangle(525, 30, 150, 60);
        this.xAnterior = bounds.x;
    }

    public void processarEntrada() {
        if (Gdx.input.isKeyJustPressed(Keys.NUM_1)) tipo = Tipo.RECICLAVEL;
        if (Gdx.input.isKeyJustPressed(Keys.NUM_2)) tipo = Tipo.REJEITO;
        if (Gdx.input.isKeyJustPressed(Keys.NUM_3)) tipo = Tipo.ORGANICO;
    }

    public void atualizar(float delta) {
        if (Gdx.input.isKeyPressed(Keys.A)) bounds.x -= velocidade * delta;
        if (Gdx.input.isKeyPressed(Keys.D)) bounds.x += velocidade * delta;
        bounds.x = MathUtils.clamp(bounds.x, 0, larguraTela - bounds.width);

        pulo = Math.max(0, pulo - delta * 4f);
        tremor = Math.max(0, tremor - delta * 5f);

        float dx = bounds.x - xAnterior;
        float alvo = MathUtils.clamp(-dx * 0.8f, -12f, 12f);
        inclinacao += (alvo - inclinacao) * Math.min(1f, delta * 10f);
        xAnterior = bounds.x;
    }

    public void reagir(boolean acerto) {
        pulo = 1f;
        tremor = 1f;
        tremorAcerto = acerto;
    }

    public void desenhar(SpriteBatch batch, float tempoGlobal) {
        float squashY = 1f - pulo * 0.25f;
        float squashX = 1f + pulo * 0.12f;
        float deslocaTremor = tremor * 6f * MathUtils.sin(tempoGlobal * 50f);

        float w = bounds.width * squashX;
        float h = (bounds.height + 70) * squashY;
        float x = bounds.x - (w - bounds.width) / 2f + deslocaTremor;

        Color c = Tipo.cor(tipo);
        float brilho = 1f + (tremorAcerto ? tremor * 0.4f : 0f);

        batch.setColor(
            Math.min(1f, c.r * brilho),
            Math.min(1f, c.g * brilho),
            Math.min(1f, c.b * brilho),
            1f
        );
        batch.draw(sprite, x, bounds.y, w / 2f, h / 2f, w, h, 1f, 1f, inclinacao);
        batch.setColor(Color.WHITE);
    }

    public void reposicionar() {
        bounds.x = 525;
        tipo = Tipo.RECICLAVEL;
        pulo = 0;
        tremor = 0;
        inclinacao = 0;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public int getTipo() {
        return tipo;
    }
}
