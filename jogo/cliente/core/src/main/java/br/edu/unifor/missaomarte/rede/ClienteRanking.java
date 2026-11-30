package br.edu.unifor.missaomarte.rede;

import java.util.List;

/**
 * O que as telas podem pedir ao servidor (DIP: as telas nunca falam HTTP).
 *
 * <p>Todas as respostas chegam pela {@link Resposta}, na thread do jogo. Sem
 * sessão, o jogo funciona como convidado.</p>
 */
public interface ClienteRanking {
    boolean autenticado();

    /** @return o nome da conta logada ou {@code null} no modo convidado */
    String usuarioLogado();

    /** Cria a conta e já entra nela. */
    void cadastrar(String usuario, String senha, Resposta<Void> resposta);

    void entrar(String usuario, String senha, Resposta<Void> resposta);

    /** Sai da conta: descarta a sessão local na hora e avisa o servidor. */
    void sair();

    void enviarPartida(PartidaConcluida partida, Resposta<Void> resposta);

    void buscarRankingGlobal(Resposta<List<ItemRankingGlobal>> resposta);

    void buscarHistorico(Resposta<List<ItemHistorico>> resposta);

    /** Confere se o servidor responde em {@code /actuator/health}. */
    void verificarServidor(Resposta<Void> resposta);

    String enderecoServidor();

    /** Troca o endereço do servidor. A sessão é descartada (ela pertence ao servidor anterior). */
    void alterarServidor(ConfiguracaoServidor configuracao);
}
