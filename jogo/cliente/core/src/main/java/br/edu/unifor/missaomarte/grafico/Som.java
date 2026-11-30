package br.edu.unifor.missaomarte.grafico;

/** Efeitos sonoros do jogo e o arquivo de cada um (em {@code assets/sons}). */
public enum Som {
    EMBARQUE("sons/embarque.wav"),
    COMBUSTIVEL("sons/combustivel.wav"),
    COLISAO("sons/colisao.wav"),
    VITORIA("sons/vitoria.wav"),
    DERROTA("sons/derrota.wav");

    private final String arquivo;

    Som(String arquivo) {
        this.arquivo = arquivo;
    }

    public String getArquivo() {
        return arquivo;
    }
}
