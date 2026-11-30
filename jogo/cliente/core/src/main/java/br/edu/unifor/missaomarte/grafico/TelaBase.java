package br.edu.unifor.missaomarte.grafico;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.ArrayList;
import java.util.List;

/**
 * Base das telas: viewport, botões tocáveis e atalhos de desenho.
 *
 * <p>O {@link ExtendViewport} trabalha em unidades virtuais (no mínimo 960 x 640).
 * Assim a interface tem o mesmo tamanho relativo no monitor e no celular, e o
 * toque é convertido para essas unidades com {@code viewport.unproject}.</p>
 */
public abstract class TelaBase extends ScreenAdapter {
    public static final float LARGURA_MINIMA = 960f;
    public static final float ALTURA_MINIMA = 640f;
    protected static final Color FUNDO_BOTAO = new Color(0.16f, 0.18f, 0.32f, 1f);
    protected static final Color BORDA_BOTAO = new Color(0.45f, 0.55f, 0.95f, 1f);

    protected final MissaoMarteJogo jogo;
    protected final Viewport viewport = new ExtendViewport(LARGURA_MINIMA, ALTURA_MINIMA);
    protected final List<Botao> botoes = new ArrayList<>();
    private final Vector2 toque = new Vector2();

    protected TelaBase(MissaoMarteJogo jogo) {
        this.jogo = jogo;
    }

    @Override
    public final void render(float delta) {
        if (atalhoDeSomAtivo() && Gdx.input.isKeyJustPressed(Keys.M)) {
            jogo.getRecursos().alternarSom();
        }
        if (processarToque()) {
            return;
        }
        if (atualizar(delta)) {
            return;
        }
        ScreenUtils.clear(0.03f, 0.03f, 0.09f, 1f);
        viewport.apply();
        jogo.getFormas().setProjectionMatrix(viewport.getCamera().combined);
        jogo.getBatch().setProjectionMatrix(viewport.getCamera().combined);
        desenhar(delta);
        desenharBotoes();
    }

    /**
     * Lê o teclado e aplica a lógica do quadro.
     *
     * @return {@code true} se a tela foi trocada (o quadro atual não deve mais ser desenhado)
     */
    protected abstract boolean atualizar(float delta);

    protected abstract void desenhar(float delta);

    /** @return {@code true} se um botão foi acionado (ele pode ter trocado de tela) */
    private boolean processarToque() {
        if (!Gdx.input.justTouched()) {
            return false;
        }
        toque.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(toque);
        for (Botao botao : List.copyOf(botoes)) {
            if (botao.contem(toque.x, toque.y)) {
                botao.acionar();
                return true;
            }
        }
        return tocouForaDosBotoes(toque.x, toque.y);
    }

    /** Telas com campo de texto desligam o atalho M (a letra faz parte do texto). */
    protected boolean atalhoDeSomAtivo() {
        return true;
    }

    /** Toque fora dos botões. Por padrão não faz nada. */
    protected boolean tocouForaDosBotoes(float x, float y) {
        return false;
    }

    protected Botao adicionarBotao(float x, float y, float largura, float altura, String rotulo, Runnable acao) {
        Botao botao = new Botao(x, y, largura, altura, rotulo, acao);
        botoes.add(botao);
        return botao;
    }

    protected void desenharBotoes() {
        if (botoes.isEmpty()) {
            return;
        }
        ShapeRenderer formas = jogo.getFormas();
        formas.begin(ShapeType.Filled);
        formas.setColor(FUNDO_BOTAO);
        for (Botao botao : botoes) {
            Rectangle a = botao.getArea();
            formas.rect(a.x, a.y, a.width, a.height);
        }
        formas.end();
        formas.begin(ShapeType.Line);
        formas.setColor(BORDA_BOTAO);
        for (Botao botao : botoes) {
            Rectangle a = botao.getArea();
            formas.rect(a.x, a.y, a.width, a.height);
        }
        formas.end();

        SpriteBatch batch = jogo.getBatch();
        BitmapFont fonte = jogo.getFonte();
        batch.begin();
        for (Botao botao : botoes) {
            Rectangle a = botao.getArea();
            fonte.draw(batch, botao.getRotulo(), a.x, a.y + a.height / 2f + fonte.getCapHeight() / 2f,
                    a.width, Align.center, false);
        }
        batch.end();
    }

    protected float largura() {
        return viewport.getWorldWidth();
    }

    protected float altura() {
        return viewport.getWorldHeight();
    }

    /** Desenha linhas de texto a partir do topo; deve ser chamado entre {@code batch.begin()} e {@code end()}. */
    protected void texto(String texto, float x, float y) {
        jogo.getFonte().draw(jogo.getBatch(), texto, x, y);
    }

    protected void textoCentralizado(String texto, float y) {
        jogo.getFonte().draw(jogo.getBatch(), texto, 0, y, largura(), Align.center, false);
    }

    @Override
    public void resize(int largura, int altura) {
        viewport.update(largura, altura, true);
        reposicionarBotoes();
    }

    /** Chamado quando a janela muda de tamanho: as telas recriam os botões conforme a nova largura e altura. */
    protected void reposicionarBotoes() {
    }
}
