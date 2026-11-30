package br.edu.unifor.missaomarte.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Fluxo do cliente com um servidor falso: sem rede, sem janela, respostas na hora. */
class ClienteRankingHttpTest {

    /** Transporte falso: grava os pedidos e responde com o que estiver na fila. */
    static final class ServidorFalso implements TransporteHttp {
        final List<PedidoHttp> pedidos = new ArrayList<>();
        final Deque<Object[]> respostas = new ArrayDeque<>();

        void responder(int status, String corpo) {
            respostas.add(new Object[] {status, corpo});
        }

        void desligado() {
            respostas.add(new Object[] {-1, null});
        }

        @Override
        public void enviar(PedidoHttp pedido, Retorno retorno) {
            pedidos.add(pedido);
            Object[] r = respostas.isEmpty() ? new Object[] {200, "{}"} : respostas.poll();
            if ((int) r[0] < 0) {
                retorno.falhaDeConexao("ConnectException");
            } else {
                retorno.resposta((int) r[0], (String) r[1]);
            }
        }
    }

    /** Guarda o resultado da chamada. */
    static final class Captura<T> implements Resposta<T> {
        T valor;
        String falha;
        boolean sucesso;

        @Override
        public void sucesso(T v) {
            sucesso = true;
            valor = v;
        }

        @Override
        public void falha(String motivo) {
            falha = motivo;
        }
    }

    private static final String TOKEN = "{\"token\":\"tk-1\",\"expiraEm\":\"2026-11-30T02:00:00Z\",\"usuario\":\"igor\"}";
    private static final PartidaConcluida PARTIDA = new PartidaConcluida(48, "FACIL", "CLASSICO", 4, 60, "VITORIA");

    private ServidorFalso servidor;
    private ClienteRankingHttp cliente;

    @BeforeEach
    void preparar() {
        servidor = new ServidorFalso();
        cliente = new ClienteRankingHttp(new ConfiguracaoServidor("http://localhost:8080/"), servidor);
    }

    private void entrar() {
        servidor.responder(200, TOKEN);
        cliente.entrar("igor", "segredo123", new Captura<>());
    }

    @Test
    void loginGuardaASessaoEUsaOTokenNasRotasProtegidas() {
        Captura<Void> login = new Captura<>();
        servidor.responder(200, TOKEN);
        cliente.entrar("igor", "segredo123", login);
        assertTrue(login.sucesso);
        assertTrue(cliente.autenticado());
        assertEquals("igor", cliente.usuarioLogado());
        PedidoHttp pedidoLogin = servidor.pedidos.get(0);
        assertEquals("POST", pedidoLogin.getMetodo());
        assertEquals("http://localhost:8080/api/autenticacao/login", pedidoLogin.getUrl());
        assertEquals("application/json", pedidoLogin.getCabecalhos().get("Content-Type"));

        servidor.responder(201, "{\"id\":1}");
        Captura<Void> envio = new Captura<>();
        cliente.enviarPartida(PARTIDA, envio);
        assertTrue(envio.sucesso);
        assertEquals("Bearer tk-1", servidor.pedidos.get(1).getCabecalhos().get("Authorization"));
        assertFalse(servidor.pedidos.get(1).toString().contains("tk-1"), "token não aparece no toString");
    }

    @Test
    void loginErradoMostraAMensagemDoServidor() {
        servidor.responder(401, "{\"status\":401,\"erro\":\"NAO_AUTORIZADO\",\"mensagem\":\"Usuário ou senha inválidos\"}");
        Captura<Void> login = new Captura<>();
        cliente.entrar("igor", "errada", login);
        assertEquals("Usuário ou senha inválidos", login.falha);
        assertFalse(cliente.autenticado());
    }

    @Test
    void cadastroEntraAutomaticamente() {
        servidor.responder(201, "{\"id\":1,\"usuario\":\"igor\"}");
        servidor.responder(200, TOKEN);
        Captura<Void> cadastro = new Captura<>();
        cliente.cadastrar("igor", "segredo123", cadastro);
        assertTrue(cadastro.sucesso);
        assertTrue(cliente.autenticado());
        assertEquals("/api/jogadores", servidor.pedidos.get(0).getUrl().substring("http://localhost:8080".length()));
        assertEquals(2, servidor.pedidos.size());
    }

    @Test
    void servidorDesligadoNaoDerrubaOJogo() {
        servidor.desligado();
        Captura<Void> login = new Captura<>();
        cliente.entrar("igor", "segredo123", login);
        assertEquals("Não foi possível conectar ao servidor em http://localhost:8080.", login.falha);
        assertFalse(cliente.autenticado());
    }

    @Test
    void respostaQueNaoEJsonViraMensagemAmigavel() {
        servidor.responder(200, "<html>proxy</html>");
        Captura<List<ItemRankingGlobal>> ranking = new Captura<>();
        cliente.buscarRankingGlobal(ranking);
        assertEquals("Resposta inesperada do servidor.", ranking.falha);
    }

    @Test
    void erro401EmRotaProtegidaDescartaASessao() {
        entrar();
        servidor.responder(401, "{\"mensagem\":\"Sessão inválida ou expirada. Entre novamente.\"}");
        Captura<List<ItemHistorico>> historico = new Captura<>();
        cliente.buscarHistorico(historico);
        assertEquals("Sessão inválida ou expirada. Entre novamente.", historico.falha);
        assertFalse(cliente.autenticado(), "voltou ao modo convidado");
    }

    @Test
    void semSessaoRotaProtegidaNemChamaARede() {
        Captura<Void> envio = new Captura<>();
        cliente.enviarPartida(PARTIDA, envio);
        assertEquals("Entre na sua conta primeiro.", envio.falha);
        assertTrue(servidor.pedidos.isEmpty());
    }

    @Test
    void rankingGlobalEPublico() {
        servidor.responder(200, "[{\"posicao\":1,\"usuario\":\"asafe\",\"pontuacao\":70,\"dificuldade\":\"FACIL\"}]");
        Captura<List<ItemRankingGlobal>> ranking = new Captura<>();
        cliente.buscarRankingGlobal(ranking);
        assertEquals(1, ranking.valor.size());
        assertNull(servidor.pedidos.get(0).getCabecalhos().get("Authorization"));
    }

    @Test
    void sairDescartaASessaoNaHoraEAvisaOServidor() {
        entrar();
        servidor.desligado();
        cliente.sair();
        assertFalse(cliente.autenticado());
        PedidoHttp sair = servidor.pedidos.get(1);
        assertEquals("http://localhost:8080/api/autenticacao/sair", sair.getUrl());
        assertEquals("Bearer tk-1", sair.getCabecalhos().get("Authorization"));
    }

    @Test
    void trocarDeServidorEncerraASessao() {
        entrar();
        cliente.alterarServidor(new ConfiguracaoServidor("http://192.168.0.10:8080"));
        assertFalse(cliente.autenticado());
        assertEquals("http://192.168.0.10:8080", cliente.enderecoServidor());
    }
}
