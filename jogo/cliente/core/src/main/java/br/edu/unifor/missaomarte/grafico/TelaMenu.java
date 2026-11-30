package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.repository.RankingEntry;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Menu principal. Cada opção funciona pelo número no teclado ou por toque/clique.
 *
 * <p>As opções são montadas em {@link #opcoes()}: para acrescentar uma opção
 * (por exemplo, entrar na conta), basta incluir uma linha ali.</p>
 */
public class TelaMenu extends TelaBase {
    private static final float LARGURA_BOTAO = 420f;
    private static final float ALTURA_BOTAO = 48f;
    private static final float ESPACO = 10f;
    private static final int[] TECLAS = {Keys.NUM_1, Keys.NUM_2, Keys.NUM_3, Keys.NUM_4, Keys.NUM_5, Keys.NUM_6};
    private static final int[] TECLAS_NUMPAD = {Keys.NUMPAD_1, Keys.NUMPAD_2, Keys.NUMPAD_3, Keys.NUMPAD_4,
            Keys.NUMPAD_5, Keys.NUMPAD_6};

    private List<Opcao> opcoes = List.of();
    private String aviso = "";
    private boolean confirmandoLimpeza;

    public TelaMenu(MissaoMarteJogo jogo) {
        this(jogo, "");
    }

    /** @param aviso mensagem mostrada no rodapé (por exemplo, "sessão expirada") */
    public TelaMenu(MissaoMarteJogo jogo, String aviso) {
        super(jogo);
        this.aviso = aviso;
    }

    /** Uma linha do menu. */
    protected static final class Opcao {
        final String rotulo;
        final Runnable acao;

        Opcao(String rotulo, Runnable acao) {
            this.rotulo = rotulo;
            this.acao = acao;
        }
    }

    /** Convidado e logado têm menus diferentes, como na versão-base. */
    protected List<Opcao> opcoes() {
        List<Opcao> lista = new ArrayList<>();
        if (jogo.getClienteRanking().autenticado()) {
            String conta = jogo.getClienteRanking().usuarioLogado();
            lista.add(new Opcao("Jogar", () -> jogo.trocarTela(
                    new TelaNovaPartida(jogo, new FormularioNovaPartida(conta)))));
            lista.add(new Opcao("Ranking global", () -> jogo.trocarTela(new TelaRanking(jogo))));
            lista.add(new Opcao("Meu histórico", () -> jogo.trocarTela(new TelaHistorico(jogo))));
            lista.add(new Opcao("Sair da conta", this::sairDaConta));
        } else {
            lista.add(new Opcao("Jogar", () -> jogo.trocarTela(new TelaNovaPartida(jogo))));
            lista.add(new Opcao("Ranking local", () -> jogo.trocarTela(new TelaRanking(jogo))));
            lista.add(new Opcao(confirmandoLimpeza ? "Confirmar: limpar ranking" : "Limpar ranking local",
                    this::limparRanking));
            lista.add(new Opcao("Entrar ou criar conta", () -> jogo.trocarTela(new TelaEntrada(jogo))));
        }
        lista.add(new Opcao("Servidor", () -> jogo.trocarTela(new TelaServidor(jogo))));
        lista.add(new Opcao("Sair do jogo", () -> Gdx.app.exit()));
        return lista;
    }

    private void sairDaConta() {
        jogo.getClienteRanking().sair();
        aviso = "Você saiu da conta. Modo convidado.";
        reposicionarBotoes();
    }

    private void limparRanking() {
        if (!confirmandoLimpeza) {
            confirmandoLimpeza = true;
            aviso = "Escolha a opção de novo para confirmar.";
        } else {
            jogo.getJogoService().resetarRanking();
            confirmandoLimpeza = false;
            aviso = "Ranking local apagado.";
        }
        reposicionarBotoes();
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        opcoes = opcoes();
        float x = (largura() - LARGURA_BOTAO) / 2f;
        float y = altura() - 210f;
        for (int i = 0; i < opcoes.size(); i++) {
            Opcao opcao = opcoes.get(i);
            adicionarBotao(x, y - i * (ALTURA_BOTAO + ESPACO), LARGURA_BOTAO, ALTURA_BOTAO,
                    (i + 1) + "  " + opcao.rotulo, opcao.acao);
        }
    }

    @Override
    protected boolean atualizar(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            Gdx.app.exit();
            return true;
        }
        for (int i = 0; i < opcoes.size() && i < TECLAS.length; i++) {
            if (Gdx.input.isKeyJustPressed(TECLAS[i]) || Gdx.input.isKeyJustPressed(TECLAS_NUMPAD[i])) {
                opcoes.get(i).acao.run();
                return true;
            }
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        jogo.getBatch().begin();
        textoCentralizado("MISSÃO MARTE UNIFOR", altura() - 60f);
        textoCentralizado(subtitulo(), altura() - 100f);
        if (!jogo.getClienteRanking().autenticado()) {
            Optional<RankingEntry> recorde = jogo.getJogoService().recordeAtual();
            textoCentralizado(recorde.map(r -> "Recorde local: " + r.getNomePiloto() + " - " + r.getPontuacao()
                    + " pts").orElse("Nenhum recorde local ainda."), altura() - 135f);
        }
        textoCentralizado(aviso, 100f);
        textoCentralizado("Som: " + (jogo.getRecursos().isSomLigado() ? "ligado" : "desligado")
                + " (tecla M)    ESC sai do jogo", 60f);
        jogo.getBatch().end();
    }

    /** Linha abaixo do título. */
    protected String subtitulo() {
        if (jogo.getClienteRanking().autenticado()) {
            return "Conectado como " + jogo.getClienteRanking().usuarioLogado() + "  -  ranking global";
        }
        return "Modo convidado  -  ranking local";
    }
}
