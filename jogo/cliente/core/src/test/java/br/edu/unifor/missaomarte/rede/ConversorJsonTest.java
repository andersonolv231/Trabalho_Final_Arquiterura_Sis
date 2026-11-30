package br.edu.unifor.missaomarte.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Mapa;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.ModoJogo;
import br.edu.unifor.missaomarte.model.Nave;
import br.edu.unifor.missaomarte.service.Comando;
import br.edu.unifor.missaomarte.service.Partida;
import java.time.Clock;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ConversorJsonTest {

    private static Partida partidaVencida(ModoJogo modo) {
        Missao missao = new Missao(new Mapa(2), new Nave("T", 0, 0));
        missao.adicionarPassageiro(new Astronauta("A", 1, 0));
        Partida partida = new Partida("Igor", Dificuldade.FACIL, modo, missao, new Random(1), Clock.systemUTC());
        partida.executar(Comando.DIREITA);
        partida.executar(Comando.EMBARCAR);
        partida.executar(Comando.ESQUERDA);
        return partida;
    }

    @Test
    void partidaViraOJsonDaApi() {
        Map<String, Object> json = JsonSimples.lerObjeto(
                ConversorJson.partida(PartidaConcluida.de(partidaVencida(ModoJogo.EXPEDICAO))));
        assertEquals(30L - 2 + 20, json.get("pontuacao"));
        assertEquals("FACIL", json.get("dificuldade"));
        assertEquals("EXPEDICAO", json.get("modo"));
        assertEquals(1L, json.get("passageirosResgatados"));
        assertEquals("VITORIA", json.get("resultado"));
        assertTrue(json.get("duracaoSegundos") instanceof Long);
    }

    @Test
    void partidaEmAndamentoNaoPodeSerEnviada() {
        Missao missao = new Missao(new Mapa(2), new Nave("T", 0, 0));
        missao.adicionarPassageiro(new Astronauta("A", 1, 0));
        Partida partida = new Partida("Igor", Dificuldade.FACIL, missao, new Random(1), Clock.systemUTC());
        assertThrows(IllegalStateException.class, () -> PartidaConcluida.de(partida));
    }

    @Test
    void leASessaoEExigeToken() {
        Sessao sessao = ConversorJson.lerSessao(
                "{\"token\":\"abc123\",\"expiraEm\":\"2026-11-30T02:00:00Z\",\"usuario\":\"igor\"}");
        assertEquals("igor", sessao.getUsuario());
        assertEquals("abc123", sessao.getToken());
        assertFalse(sessao.toString().contains("abc123"), "token não aparece no toString");
        assertThrows(IllegalArgumentException.class, () -> ConversorJson.lerSessao("{\"usuario\":\"igor\"}"));
    }

    @Test
    void leRankingEHistoricoInclusiveVazios() {
        List<ItemRankingGlobal> ranking = ConversorJson.lerRanking("[{\"posicao\":1,\"usuario\":\"igor\","
                + "\"pontuacao\":48,\"dificuldade\":\"FACIL\",\"modo\":\"CLASSICO\",\"data\":\"2026-11-29T10:00:00Z\"}]");
        assertEquals(1, ranking.size());
        assertEquals("igor", ranking.get(0).getUsuario());
        assertEquals(48, ranking.get(0).getPontuacao());
        assertTrue(ConversorJson.lerRanking("[]").isEmpty());

        List<ItemHistorico> historico = ConversorJson.lerHistorico("[{\"id\":3,\"pontuacao\":0,\"dificuldade\":"
                + "\"MEDIO\",\"passageirosResgatados\":2,\"duracaoSegundos\":40,\"resultado\":\"DERROTA\","
                + "\"data\":\"2026-11-29T13:05:00.123Z\"}]");
        assertEquals("DERROTA", historico.get(0).getResultado());
        assertNull(historico.get(0).getModo(), "servidor antigo sem o campo modo");
        assertEquals(40L, historico.get(0).getDuracaoSegundos());
        assertTrue(ConversorJson.lerHistorico("[]").isEmpty());
    }

    @Test
    void formataADataDoHistoricoNoFusoDoAparelho() {
        assertEquals("29/11 10:05", ItemHistorico.formatarData("2026-11-29T13:05:00.123Z", ZoneId.of("America/Fortaleza")));
        assertEquals("texto-estranho", ItemHistorico.formatarData("texto-estranho", ZoneId.of("UTC")));
        assertEquals("", ItemHistorico.formatarData(null, ZoneId.of("UTC")));
    }

    @Test
    void mensagemDeErroUsaOCampoOuAMensagemENuncaOCorpoBruto() {
        assertEquals("o usuário deve ter entre 3 e 30 caracteres", ConversorJson.mensagemDeErro(400,
                "{\"status\":400,\"erro\":\"VALIDACAO\",\"mensagem\":\"Dados inválidos\","
                        + "\"campos\":{\"usuario\":\"o usuário deve ter entre 3 e 30 caracteres\"}}"));
        assertEquals("Usuário ou senha inválidos", ConversorJson.mensagemDeErro(401,
                "{\"status\":401,\"erro\":\"NAO_AUTORIZADO\",\"mensagem\":\"Usuário ou senha inválidos\",\"campos\":{}}"));
        String html = ConversorJson.mensagemDeErro(502, "<html><body>Bad Gateway stacktrace</body></html>");
        assertFalse(html.contains("<html>"));
        assertEquals(ConversorJson.mensagemPadrao(502), html);
        assertEquals(ConversorJson.mensagemPadrao(401), ConversorJson.mensagemDeErro(401, ""));
        assertTrue(ConversorJson.mensagemPadrao(418).contains("418"));
    }
}
