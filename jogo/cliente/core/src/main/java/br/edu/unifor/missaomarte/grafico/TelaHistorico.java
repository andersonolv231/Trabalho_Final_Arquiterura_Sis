package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.rede.ItemHistorico;
import br.edu.unifor.missaomarte.rede.Resposta;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import java.util.List;

/** Últimas 10 partidas do jogador logado, vindas do servidor (carregando, pronto ou erro). */
public class TelaHistorico extends TelaBase {
    private List<ItemHistorico> partidas = List.of();
    private boolean carregando = true;
    private String erro;

    public TelaHistorico(MissaoMarteJogo jogo) {
        super(jogo);
    }

    @Override
    public void show() {
        carregar();
    }

    private void carregar() {
        carregando = true;
        erro = null;
        jogo.getClienteRanking().buscarHistorico(new Resposta<>() {
            @Override
            public void sucesso(List<ItemHistorico> valor) {
                partidas = valor;
                carregando = false;
            }

            @Override
            public void falha(String motivo) {
                erro = motivo;
                carregando = false;
                if (!jogo.getClienteRanking().autenticado() && jogo.getScreen() == TelaHistorico.this) {
                    jogo.trocarTela(new TelaMenu(jogo, motivo + " Você voltou ao modo convidado."));
                }
            }
        });
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        adicionarBotao(largura() / 2f - 260f, 40f, 240f, 50f, "Voltar", this::voltar);
        adicionarBotao(largura() / 2f + 20f, 40f, 240f, 50f, "Atualizar (R)", this::carregar);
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
        if (!carregando && Gdx.input.isKeyJustPressed(Keys.R)) {
            carregar();
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        jogo.getBatch().begin();
        textoCentralizado("MEU HISTÓRICO - " + jogo.getClienteRanking().usuarioLogado(), altura() - 60f);
        float y = altura() - 120f;
        if (carregando) {
            textoCentralizado("Carregando...", y);
        } else if (erro != null) {
            textoCentralizado(erro, y);
            textoCentralizado("Pressione R para tentar de novo.", y - 36f);
        } else if (partidas.isEmpty()) {
            textoCentralizado("Você ainda não enviou nenhuma partida.", y);
        } else {
            float x = largura() / 2f - 380f;
            for (ItemHistorico p : partidas) {
                texto(String.format("%s   %-8s   %s   %d pts   %ds%s", p.getDataFormatada(), p.getResultado(),
                        p.getDificuldade(), p.getPontuacao(), p.getDuracaoSegundos(),
                        "EXPEDICAO".equals(p.getModo()) ? "   (Expedição)" : ""), x, y);
                y -= 34f;
            }
        }
        jogo.getBatch().end();
    }
}
