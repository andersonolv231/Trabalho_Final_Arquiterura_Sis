package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.repository.RankingEntry;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import java.util.List;

/** Ranking local (Top 5) do modo convidado. Leitura síncrona: é um arquivo pequeno na máquina. */
public class TelaRanking extends TelaBase {
    private List<RankingEntry> ranking = List.of();

    public TelaRanking(MissaoMarteJogo jogo) {
        super(jogo);
    }

    @Override
    public void show() {
        ranking = jogo.getJogoService().listarRanking();
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        adicionarBotao((largura() - 240f) / 2f, 40f, 240f, 50f, "Voltar", this::voltar);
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
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        jogo.getBatch().begin();
        textoCentralizado("RANKING LOCAL - TOP 5", altura() - 60f);
        float y = altura() - 130f;
        if (ranking.isEmpty()) {
            textoCentralizado("Nenhuma vitória registrada ainda.", y);
        }
        float x = largura() / 2f - 330f;
        int posicao = 1;
        for (RankingEntry e : ranking) {
            texto(String.format("%d.  %-20s %4d pts   %-8s  %d passageiros  %ds", posicao++, e.getNomePiloto(),
                    e.getPontuacao(), e.getDificuldade(), e.getPassageirosResgatados(), e.getTempoJogoSegundos()), x, y);
            y -= 40f;
        }
        jogo.getBatch().end();
    }
}
