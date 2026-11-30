package br.edu.unifor.missaomarte.servidor.partida;

/**
 * Cópia mínima da dificuldade do jogo, só com o que o servidor precisa para
 * recusar resultados impossíveis.
 *
 * <p>Está duplicada de propósito: o servidor não depende do código do cliente.
 * Se a regra mudar no {@code dominio} do cliente, estes números precisam ser
 * atualizados aqui (e o teste {@code PartidaControllerTest} avisa).</p>
 */
public enum Dificuldade {
    //       pontos iniciais  passageiros  células (modo Expedição)
    FACIL(30, 4, 1),
    MEDIO(20, 5, 2),
    DIFICIL(15, 5, 3);

    /** Maior pontuação de um passageiro (Astronauta). */
    static final int MAIOR_PONTUACAO_PASSAGEIRO = 20;
    /** Carga de uma célula de combustível do modo Expedição. */
    static final int CARGA_CELULA = 6;

    private final int pontuacaoInicial;
    private final int passageiros;
    private final int celulas;

    Dificuldade(int pontuacaoInicial, int passageiros, int celulas) {
        this.pontuacaoInicial = pontuacaoInicial;
        this.passageiros = passageiros;
        this.celulas = celulas;
    }

    public int getPassageiros() {
        return passageiros;
    }

    /** Teto teórico: pontos iniciais + todos os passageiros valendo o máximo + todas as células. */
    public int pontuacaoMaxima(ModoJogo modo) {
        int bonus = modo == ModoJogo.EXPEDICAO ? celulas * CARGA_CELULA : 0;
        return pontuacaoInicial + passageiros * MAIOR_PONTUACAO_PASSAGEIRO + bonus;
    }
}
