package br.edu.unifor.missaomarte.model;

/**
 * Modo de jogo escolhido no menu (melhoria da Fase 7).
 *
 * <ul>
 *   <li>{@link #CLASSICO}: exatamente o jogo das fases anteriores.</li>
 *   <li>{@link #EXPEDICAO}: o mesmo jogo com células de combustível no mapa.</li>
 * </ul>
 *
 * <p>O modo clássico continua sendo o padrão de todos os construtores e
 * métodos antigos, então o comportamento anterior não muda.</p>
 */
public enum ModoJogo {
    CLASSICO("Clássico"),
    EXPEDICAO("Expedição");

    private final String rotulo;

    ModoJogo(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Quantas células de combustível o gerador tenta colocar no mapa. */
    public int quantidadeCelulas(Dificuldade dificuldade) {
        if (this == CLASSICO) {
            return 0;
        }
        switch (dificuldade) {
            case FACIL:
                return 1;
            case MEDIO:
                return 2;
            default:
                return 3;
        }
    }

    public ModoJogo alternar() {
        return this == CLASSICO ? EXPEDICAO : CLASSICO;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
