package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.model.ModoJogo;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

/**
 * Nova partida: nome do piloto, dificuldade, tamanho do mapa e modo de jogo.
 *
 * <p>Teclado: digite o nome, setas esquerda/direita mudam a dificuldade, setas
 * cima/baixo mudam o mapa, TAB alterna o modo, ENTER começa e ESC volta.
 * No celular, tudo tem botão, e tocar no nome abre o teclado do sistema.</p>
 */
public class TelaNovaPartida extends TelaBase {
    private final FormularioNovaPartida formulario;
    private final InputAdapter digitacao = new InputAdapter() {
        @Override
        public boolean keyTyped(char caractere) {
            if (caractere == '\b') {
                formulario.apagar();
                return true;
            }
            return formulario.digitar(caractere);
        }
    };

    /**
     * Layout calculado para a menor altura do viewport (640): as linhas descem a
     * partir do topo com passo fixo e terminam acima do rodapé (dica e botões),
     * então nada se sobrepõe em janela, tela cheia ou celular.
     */
    private static final float PASSO = 70f;

    private float linha(int indice) {
        return altura() - 150f - indice * PASSO;
    }

    public TelaNovaPartida(MissaoMarteJogo jogo) {
        this(jogo, new FormularioNovaPartida());
    }

    /** Usado pelo jogador logado: o formulário já vem com o nome da conta. */
    public TelaNovaPartida(MissaoMarteJogo jogo, FormularioNovaPartida formulario) {
        super(jogo);
        this.formulario = formulario;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(digitacao);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    protected boolean atalhoDeSomAtivo() {
        return formulario.isNomeFixo();
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        float centro = largura() / 2f;
        if (!formulario.isNomeFixo()) {
            adicionarBotao(centro + 160f, linha(0) - 16f, 150f, 46f, "Editar", this::pedirNome);
        }
        adicionarBotao(centro - 310f, linha(1) - 16f, 60f, 46f, "<", formulario::dificuldadeAnterior);
        adicionarBotao(centro + 250f, linha(1) - 16f, 60f, 46f, ">", formulario::proximaDificuldade);
        adicionarBotao(centro - 310f, linha(2) - 16f, 60f, 46f, "-", formulario::diminuirMapa);
        adicionarBotao(centro + 250f, linha(2) - 16f, 60f, 46f, "+", formulario::aumentarMapa);
        adicionarBotao(centro - 310f, linha(3) - 16f, 620f, 46f, "Alternar modo", formulario::alternarModo);
        adicionarBotao(centro - 310f, 50f, 280f, 56f, "Voltar", this::voltar);
        adicionarBotao(centro + 30f, 50f, 280f, 56f, "Iniciar missão", this::iniciar);
    }

    /** Caixa de texto do sistema (no Android abre o teclado virtual). */
    private void pedirNome() {
        Gdx.input.getTextInput(new Input.TextInputListener() {
            @Override
            public void input(String texto) {
                Gdx.app.postRunnable(() -> formulario.definirNome(texto));
            }

            @Override
            public void canceled() {
            }
        }, "Nome do piloto", formulario.getNome(), "Piloto");
    }

    private void voltar() {
        jogo.trocarTela(new TelaMenu(jogo));
    }

    private void iniciar() {
        jogo.trocarTela(new TelaPartida(jogo, jogo.getJogoService().iniciarPartida(formulario.getNome(),
                formulario.getDificuldade(), formulario.getTamanhoMapa(), formulario.getModo())));
    }

    @Override
    protected boolean atualizar(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            voltar();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.NUMPAD_ENTER)) {
            iniciar();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Keys.LEFT)) {
            formulario.dificuldadeAnterior();
        }
        if (Gdx.input.isKeyJustPressed(Keys.RIGHT)) {
            formulario.proximaDificuldade();
        }
        if (Gdx.input.isKeyJustPressed(Keys.UP)) {
            formulario.aumentarMapa();
        }
        if (Gdx.input.isKeyJustPressed(Keys.DOWN)) {
            formulario.diminuirMapa();
        }
        if (Gdx.input.isKeyJustPressed(Keys.TAB)) {
            formulario.alternarModo();
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        float centro = largura() / 2f;
        jogo.getBatch().begin();
        textoCentralizado("NOVA PARTIDA", altura() - 60f);
        String nome = formulario.getNome().isEmpty() && !formulario.isNomeFixo()
                ? "(digite seu nome)" : formulario.getNome();
        boolean cursor = !formulario.isNomeFixo() && (System.currentTimeMillis() / 500) % 2 == 0;
        texto("Piloto: " + nome + (cursor ? "_" : ""), centro - 310f, linha(0) + 14f);
        texto("Dificuldade: " + formulario.getDificuldade(), centro - 230f, linha(1) + 14f);
        texto("Mapa: " + formulario.getTamanhoMapa() + "  (de -" + formulario.getTamanhoMapa() + " a +"
                + formulario.getTamanhoMapa() + ", mínimo " + formulario.tamanhoMinimoMapa() + ")",
                centro - 230f, linha(2) + 14f);
        textoCentralizado("Modo: " + formulario.getModo() + (formulario.getModo() == ModoJogo.EXPEDICAO
                ? "  -  células de combustível (F) no mapa" : "  -  o jogo original"), linha(3) - 34f);
        textoCentralizado("Setas: dificuldade e mapa   TAB: modo   ENTER: começar   ESC: voltar", 150f);
        jogo.getBatch().end();
    }
}
