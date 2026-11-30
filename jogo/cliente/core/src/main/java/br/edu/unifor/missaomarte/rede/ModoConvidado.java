package br.edu.unifor.missaomarte.rede;

import java.util.List;

/** Cliente sem servidor: tudo falha com uma mensagem clara e o jogo segue como convidado. */
public class ModoConvidado implements ClienteRanking {
    private static final String MOTIVO = "modo convidado (sem servidor)";

    @Override
    public boolean autenticado() {
        return false;
    }

    @Override
    public String usuarioLogado() {
        return null;
    }

    @Override
    public void cadastrar(String usuario, String senha, Resposta<Void> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public void entrar(String usuario, String senha, Resposta<Void> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public void sair() {
    }

    @Override
    public void enviarPartida(PartidaConcluida partida, Resposta<Void> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public void buscarRankingGlobal(Resposta<List<ItemRankingGlobal>> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public void buscarHistorico(Resposta<List<ItemHistorico>> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public void verificarServidor(Resposta<Void> resposta) {
        resposta.falha(MOTIVO);
    }

    @Override
    public String enderecoServidor() {
        return "(sem servidor)";
    }

    @Override
    public void alterarServidor(ConfiguracaoServidor configuracao) {
    }
}
