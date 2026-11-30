package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.rede.ItemRankingGlobal;
import br.edu.unifor.missaomarte.rede.Resposta;
import br.edu.unifor.missaomarte.repository.RankingEntry;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import java.util.List;

/**
 * Ranking: local (Top 5, leitura síncrona) no modo convidado; global (Top 10,
 * pelo servidor, assíncrono) para quem está logado.
 *
 * <p>O ranking global tem três estados visíveis: carregando, pronto e erro.
 * A tela nunca fica em branco esperando o servidor; R tenta de novo.</p>
 */
public class TelaRanking extends TelaBase {
    private enum Estado { CARREGANDO, PRONTO, ERRO }

    private final boolean global;
    private List<RankingEntry> rankingLocal = List.of();
    private List<ItemRankingGlobal> rankingGlobal = List.of();
    private Estado estado = Estado.PRONTO;
    private String erro = "";

    public TelaRanking(MissaoMarteJogo jogo) {
        super(jogo);
        this.global = jogo.getClienteRanking().autenticado();
    }

    @Override
    public void show() {
        if (global) {
            carregarGlobal();
        } else {
            rankingLocal = jogo.getJogoService().listarRanking();
        }
    }

    private void carregarGlobal() {
        estado = Estado.CARREGANDO;
        jogo.getClienteRanking().buscarRankingGlobal(new Resposta<>() {
            @Override
            public void sucesso(List<ItemRankingGlobal> valor) {
                rankingGlobal = valor;
                estado = Estado.PRONTO;
            }

            @Override
            public void falha(String motivo) {
                erro = motivo;
                estado = Estado.ERRO;
            }
        });
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        adicionarBotao(largura() / 2f - 260f, 40f, 240f, 50f, "Voltar", this::voltar);
        if (global) {
            adicionarBotao(largura() / 2f + 20f, 40f, 240f, 50f, "Atualizar (R)", this::carregarGlobal);
        }
    }

    private void voltar() {
        jogo.trocarTela(new TelaMenu(jogo));
    }

    @Override
    protected boolean atualizar(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            voltar();
            return true;
        }
        if (global && estado != Estado.CARREGANDO && Gdx.input.isKeyJustPressed(Keys.R)) {
            carregarGlobal();
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        jogo.getBatch().begin();
        if (global) {
            desenharGlobal();
        } else {
            desenharLocal();
        }
        jogo.getBatch().end();
    }

    private void desenharLocal() {
        textoCentralizado("RANKING LOCAL - TOP 5", altura() - 60f);
        float y = altura() - 130f;
        if (rankingLocal.isEmpty()) {
            textoCentralizado("Nenhuma vitória registrada ainda.", y);
        }
        float x = largura() / 2f - 330f;
        int posicao = 1;
        for (RankingEntry e : rankingLocal) {
            texto(String.format("%d.  %s   %d pts   %s   %d passageiros   %ds", posicao++, e.getNomePiloto(),
                    e.getPontuacao(), e.getDificuldade(), e.getPassageirosResgatados(), e.getTempoJogoSegundos()),
                    x, y);
            y -= 40f;
        }
    }

    private void desenharGlobal() {
        textoCentralizado("RANKING GLOBAL - TOP 10", altura() - 60f);
        float y = altura() - 120f;
        if (estado == Estado.CARREGANDO) {
            textoCentralizado("Carregando...", y);
            return;
        }
        if (estado == Estado.ERRO) {
            textoCentralizado(erro, y);
            textoCentralizado("Pressione R para tentar de novo.", y - 36f);
            return;
        }
        if (rankingGlobal.isEmpty()) {
            textoCentralizado("Nenhuma vitória no servidor ainda.", y);
        }
        String eu = jogo.getClienteRanking().usuarioLogado();
        float x = largura() / 2f - 330f;
        for (ItemRankingGlobal item : rankingGlobal) {
            boolean minha = item.getUsuario().equalsIgnoreCase(eu);
            texto(String.format("%s%d.  %s   %d pts   %s%s", minha ? "> " : "", item.getPosicao(), item.getUsuario(),
                    item.getPontuacao(), item.getDificuldade(),
                    "EXPEDICAO".equals(item.getModo()) ? "   (Expedição)" : ""), x, y);
            y -= 36f;
        }
    }
}
