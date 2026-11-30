package br.edu.unifor.missaomarte.rede;

/** Uma linha do ranking global ({@code GET /api/ranking}). */
public final class ItemRankingGlobal {
    private final int posicao;
    private final String usuario;
    private final int pontuacao;
    private final String dificuldade;
    private final String modo;

    public ItemRankingGlobal(int posicao, String usuario, int pontuacao, String dificuldade, String modo) {
        this.posicao = posicao;
        this.usuario = usuario;
        this.pontuacao = pontuacao;
        this.dificuldade = dificuldade;
        this.modo = modo;
    }

    public int getPosicao() {
        return posicao;
    }

    public String getUsuario() {
        return usuario;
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
}
