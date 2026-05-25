package com.catabagulho.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;

public class Main extends ApplicationAdapter {

    private static final int MENU = 0;
    private static final int JOGANDO = 1;
    private static final int FIM = 2;

    private static final int PONTOS_POR_NIVEL = 5;

    private SpriteBatch batch;
    private ShapeRenderer shape;
    private BitmapFont fonte;
    private GlyphLayout layout;

    private Texture fundo;
    private Texture texLixeira;

    private GeradorLixo gerador;
    private Cesta cesta;
    private Hud hud;
    private Particulas particulas;

    private final ArrayList<Lixo> lixos = new ArrayList<>();
    private final ArrayList<float[]> popups = new ArrayList<>();

    private int estado = MENU;
    private int pontos;
    private int vidas;
    private int nivel = 1;
    private float velQueda = 200f;
    private float intervaloSpawn = 1.2f;
    private float tempoSpawn;
    private float tempoGlobal;

    private final Rectangle botaoJogar = new Rectangle(0, 0, 320, 80);
    private final Rectangle botaoReiniciar = new Rectangle(0, 0, 320, 70);

    @Override
    public void create() {
        batch = new SpriteBatch();
        shape = new ShapeRenderer();
        fonte = new BitmapFont();
        fonte.getData().setScale(2f);
        layout = new GlyphLayout();

        fundo = new Texture("fabr.png");
        gerador = new GeradorLixo();

        texLixeira = new Texture("lixeira.png");
        texLixeira.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        cesta = new Cesta(new TextureRegion(texLixeira), w);
        hud = new Hud(fonte, shape, batch);
        particulas = new Particulas(40, w, h);

        novoJogo();
    }

    @Override
    public void render() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        float delta = Gdx.graphics.getDeltaTime();
        tempoGlobal += delta;
        particulas.atualizar(delta);

        if (estado == MENU) {
            if (entradaConfirma(botaoJogar)) {
                novoJogo();
                estado = JOGANDO;
            }
            desenharMenu();
            return;
        }

        if (estado == JOGANDO) {
            atualizarJogo(delta);
        } else if (estado == FIM && entradaConfirma(botaoReiniciar)) {
            novoJogo();
            estado = JOGANDO;
        }

        atualizarPopups(delta);
        desenharJogo();
        if (estado == FIM) desenharFim();
    }

    private void atualizarJogo(float delta) {
        cesta.processarEntrada();
        cesta.atualizar(delta);

        nivel = 1 + Math.max(0, pontos) / PONTOS_POR_NIVEL;
        velQueda = Math.min(520f, 200f + (nivel - 1) * 40f);
        intervaloSpawn = Math.max(0.45f, 1.2f - (nivel - 1) * 0.09f);

        tempoSpawn += delta;
        if (tempoSpawn >= intervaloSpawn) {
            tempoSpawn = 0;
            float px = 200 + MathUtils.random(800f);
            lixos.add(gerador.gerarLixo(px, 500));
        }

        Iterator<Lixo> it = lixos.iterator();
        while (it.hasNext()) {
            Lixo lixo = it.next();
            lixo.cair(velQueda, delta);

            if (lixo.foiColetado(cesta.getBounds())) {
                boolean acerto = lixo.getTipo() == cesta.getTipo();
                pontos += acerto ? 1 : -1;
                cesta.reagir(acerto);
                popups.add(new float[]{lixo.getX(), lixo.getY(), 1f, acerto ? 1f : 0f});
                it.remove();
            } else if (lixo.caiuNoChao()) {
                it.remove();
                vidas--;
                cesta.reagir(false);
                if (vidas <= 0) estado = FIM;
            }
        }
    }

    private void atualizarPopups(float delta) {
        for (int i = popups.size() - 1; i >= 0; i--) {
            float[] p = popups.get(i);
            p[2] -= delta * 1.5f;
            p[1] += delta * 60f;
            if (p[2] <= 0) popups.remove(i);
        }
    }

    private void desenharJogo() {
        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();

        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(fundo, 0, 0, W, H);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        particulas.desenhar(shape);
        shape.setColor(0f, 0f, 0f, 0.22f);
        shape.rect(0, 0, W, 40);
        shape.rect(0, 0, 40, H);
        shape.rect(W - 40, 0, 40, H);
        shape.end();

        float pulso = 0.85f + 0.15f * MathUtils.sin(tempoGlobal * 5f);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (Lixo lixo : lixos) lixo.desenharHalo(shape, pulso);
        shape.end();

        batch.begin();
        for (Lixo lixo : lixos) lixo.desenhar(batch);
        for (float[] p : popups) {
            boolean acerto = p[3] > 0.5f;
            if (acerto) fonte.setColor(0.3f, 1f, 0.4f, p[2]);
            else fonte.setColor(1f, 0.35f, 0.35f, p[2]);
            fonte.draw(batch, acerto ? "+1" : "-1", p[0] + 20, p[1] + 60);
        }
        fonte.setColor(Color.WHITE);
        batch.end();

        hud.desenhar(W, H, pontos, nivel, cesta.getTipo(), vidas, tempoGlobal);

        batch.begin();
        cesta.desenhar(batch, tempoGlobal);
        batch.end();
    }

    private void desenharMenu() {
        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();
        float cx = W / 2f;

        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(fundo, 0, 0, W, H);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.55f);
        shape.rect(0, 0, W, H);
        particulas.desenhar(shape);
        shape.end();

        botaoJogar.x = cx - botaoJogar.width / 2f;
        botaoJogar.y = H / 2f - 130;
        boolean hover = dentro(botaoJogar);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(hover ? 0.30f : 0.24f, hover ? 0.85f : 0.70f, hover ? 0.46f : 0.38f, 1f);
        shape.rect(botaoJogar.x, botaoJogar.y, botaoJogar.width, botaoJogar.height);
        float fw = 90, gap = 20, fx = cx - (fw * 3 + gap * 2) / 2f, fy = H / 2f + 150;
        shape.setColor(Tipo.cor(Tipo.RECICLAVEL)); shape.rect(fx, fy, fw, 14);
        shape.setColor(Tipo.cor(Tipo.REJEITO));    shape.rect(fx + fw + gap, fy, fw, 14);
        shape.setColor(Tipo.cor(Tipo.ORGANICO));   shape.rect(fx + (fw + gap) * 2, fy, fw, 14);
        shape.end();

        batch.begin();
        fonte.getData().setScale(4f);
        fonte.setColor(0.3f, 1f, 0.5f, 1f);
        centralizado("ECOPONTO", cx, H / 2f + 110);
        fonte.getData().setScale(1.5f);
        fonte.setColor(0.9f, 0.9f, 0.95f, 1f);
        centralizado("separe o lixo na lixeira certa", cx, H / 2f + 40);
        fonte.getData().setScale(2f);
        fonte.setColor(Color.WHITE);
        centralizado("JOGAR", cx, botaoJogar.y + botaoJogar.height / 2f + 14f);
        fonte.getData().setScale(1.1f);
        fonte.setColor(0.7f, 0.7f, 0.75f, 1f);
        centralizado("[A] [D] mover    [1] [2] [3] trocar lixeira", cx, botaoJogar.y - 40);
        fonte.getData().setScale(2f);
        fonte.setColor(Color.WHITE);
        batch.end();
    }

    private void desenharFim() {
        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();
        float cx = W / 2f;
        float pw = 520, ph = 420;
        float px = cx - pw / 2f;
        float py = H / 2f - ph / 2f;
        float topo = py + ph;

        botaoReiniciar.x = cx - botaoReiniciar.width / 2f;
        botaoReiniciar.y = py + 55;
        boolean hover = dentro(botaoReiniciar);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.65f);
        shape.rect(0, 0, W, H);
        shape.setColor(0.12f, 0.13f, 0.16f, 0.97f);
        shape.rect(px, py, pw, ph);
        shape.setColor(0.24f, 0.78f, 0.40f, 1f);
        shape.rect(px, topo - 10, pw, 10);
        shape.setColor(hover ? 0.30f : 0.24f, hover ? 0.85f : 0.70f, hover ? 0.46f : 0.38f, 1f);
        shape.rect(botaoReiniciar.x, botaoReiniciar.y, botaoReiniciar.width, botaoReiniciar.height);
        shape.end();

        batch.begin();
        fonte.getData().setScale(2.4f);
        fonte.setColor(Color.WHITE);
        centralizado("GAME OVER", cx, topo - 50);
        fonte.getData().setScale(1.5f);
        fonte.setColor(0.85f, 0.85f, 0.9f, 1f);
        centralizado("Pontuacao final", cx, topo - 130);
        fonte.getData().setScale(3.2f);
        fonte.setColor(0.3f, 1f, 0.5f, 1f);
        centralizado(String.valueOf(pontos), cx, topo - 175);
        fonte.getData().setScale(1.7f);
        fonte.setColor(Color.WHITE);
        centralizado("REINICIAR", cx, botaoReiniciar.y + botaoReiniciar.height / 2f + 12f);
        fonte.getData().setScale(1.1f);
        fonte.setColor(0.7f, 0.7f, 0.75f, 1f);
        centralizado("clique ou pressione ESPACO", cx, botaoReiniciar.y - 18);
        fonte.getData().setScale(2f);
        fonte.setColor(Color.WHITE);
        batch.end();
    }

    private void centralizado(String txt, float cx, float y) {
        layout.setText(fonte, txt);
        fonte.draw(batch, txt, cx - layout.width / 2f, y);
    }

    private boolean dentro(Rectangle r) {
        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        return r.contains(mx, my);
    }

    private boolean entradaConfirma(Rectangle botao) {
        return Gdx.input.isKeyJustPressed(Keys.SPACE)
            || (Gdx.input.justTouched() && dentro(botao));
    }

    private void novoJogo() {
        lixos.clear();
        popups.clear();
        pontos = 0;
        vidas = 3;
        nivel = 1;
        velQueda = 200f;
        intervaloSpawn = 1.2f;
        tempoSpawn = 0;
        cesta.reposicionar();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shape.dispose();
        fonte.dispose();
        fundo.dispose();
        texLixeira.dispose();
        gerador.dispose();
    }
}
