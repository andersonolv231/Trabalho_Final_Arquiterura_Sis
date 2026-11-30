package br.edu.unifor.missaomarte.rede;

import br.edu.unifor.missaomarte.service.EstadoPartida;
import br.edu.unifor.missaomarte.service.Partida;

/** Dados de uma partida terminada, no formato que o servidor recebe ({@code POST /api/partidas}). */
public final class PartidaConcluida {
    private final int pontuacao;
    private final String dificuldade;
    private final String modo;
    private final int passageirosResgatados;
    private final long duracaoSegundos;
    private final String resultado;

    public PartidaConcluida(int pontuacao, String dificuldade, String modo, int passageirosResgatados,
                            long duracaoSegundos, String resultado) {
        this.pontuacao = pontuacao;
        this.dificuldade = dificuldade;
        this.modo = modo;
        this.passageirosResgatados = passageirosResgatados;
        this.duracaoSegundos = duracaoSegundos;
        this.resultado = resultado;
    }

    /** @throws IllegalStateException se a partida ainda não terminou */
    public static PartidaConcluida de(Partida partida) {
        if (partida.getEstado() == EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException("A partida ainda não terminou");
        }
        return new PartidaConcluida(Math.max(0, partida.getPontuacao()), partida.getDificuldade().name(),
                partida.getModo().name(), partida.getPassageirosResgatados(), partida.getDuracaoSegundos(),
                partida.getEstado().name());
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public String getModo() {
        return modo;
    }

    public int getPassageirosResgatados() {
        return passageirosResgatados;
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public String getResultado() {
        return resultado;
    }
}
