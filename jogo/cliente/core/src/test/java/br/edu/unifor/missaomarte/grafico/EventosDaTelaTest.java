package br.edu.unifor.missaomarte.grafico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.model.Asteroide;
import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.CelulaCombustivel;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Mapa;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Nave;
import br.edu.unifor.missaomarte.service.Comando;
import br.edu.unifor.missaomarte.service.Partida;
import br.edu.unifor.missaomarte.service.ResultadoTurno;
import java.time.Clock;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Sons e mensagens a partir dos eventos reais do domínio, sem janela e sem áudio. */
class EventosDaTelaTest {

    private static Partida partida(Missao missao) {
        return new Partida("Teste", Dificuldade.FACIL, missao, new Random(1), Clock.systemUTC());
    }

    private static Missao missao() {
        return new Missao(new Mapa(2), new Nave("T", 0, 0));
    }

    @Test
    void embarqueTocaSomEMostraMensagem() {
        Missao missao = missao();
        missao.adicionarPassageiro(new Astronauta("A", 1, 0));
        missao.adicionarPassageiro(new Astronauta("B", 2, 2));
        Partida partida = partida(missao);
        partida.executar(Comando.DIREITA);
        ResultadoTurno r = partida.executar(Comando.EMBARCAR);
        assertEquals(List.of(Som.EMBARQUE), SonsDoTurno.sons(r));
        assertEquals("Passageiro embarcado!", MensagensTurno.descrever(r));
    }

    @Test
    void colisaoECombustivelTemSom() {
        Missao missao = missao();
        missao.adicionarPassageiro(new Astronauta("A", 2, 2));
        missao.adicionarAsteroide(new Asteroide(1, 0));
        missao.adicionarCelula(new CelulaCombustivel(0, -1)); // CIMA diminui o y
        Partida partida = partida(missao);
        assertEquals(List.of(Som.COLISAO), SonsDoTurno.sons(partida.executar(Comando.DIREITA)));
        partida.executar(Comando.ESQUERDA);
        ResultadoTurno r = partida.executar(Comando.CIMA);
        assertEquals(List.of(Som.COMBUSTIVEL), SonsDoTurno.sons(r));
        assertTrue(MensagensTurno.descrever(r).contains("combustível"));
    }

    @Test
    void vitoriaTocaSomDeVitoria() {
        Missao missao = missao();
        missao.adicionarPassageiro(new Astronauta("A", 1, 0));
        Partida partida = partida(missao);
        partida.executar(Comando.DIREITA);
        partida.executar(Comando.EMBARCAR);
        ResultadoTurno r = partida.executar(Comando.ESQUERDA);
        assertEquals(List.of(Som.VITORIA), SonsDoTurno.sons(r));
        assertEquals("Missão cumprida!", MensagensTurno.descrever(r));
    }

    @Test
    void movimentoSimplesNaoTemSomNemMensagem() {
        Missao missao = missao();
        missao.adicionarPassageiro(new Astronauta("A", 2, 2));
        ResultadoTurno r = partida(missao).executar(Comando.BAIXO);
        assertTrue(SonsDoTurno.sons(r).isEmpty());
        assertEquals("", MensagensTurno.descrever(r));
    }
}
