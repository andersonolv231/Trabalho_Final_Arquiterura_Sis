package br.edu.unifor.missaomarte.grafico;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import org.junit.jupiter.api.Test;

class PosicoesAnimadasTest {

    @Test
    void primeiraVezApareceNoLugar() {
        float[] p = new PosicoesAnimadas().atualizar("nave", 3, -2, 0.016f);
        assertEquals(3f, p[0]);
        assertEquals(-2f, p[1]);
    }

    @Test
    void deslizaAteODestinoSemPassar() {
        PosicoesAnimadas animacao = new PosicoesAnimadas();
        Object nave = new Object();
        animacao.atualizar(nave, 0, 0, 0f);
        float[] p = animacao.atualizar(nave, 1, 0, 0.05f);
        assertEquals(PosicoesAnimadas.VELOCIDADE * 0.05f, p[0], 0.0001f);
        p = animacao.atualizar(nave, 1, 0, 1f);
        assertEquals(1f, p[0], "não passa do destino");
    }

    @Test
    void esqueceEntidadesQueSairam() {
        PosicoesAnimadas animacao = new PosicoesAnimadas();
        Object passageiro = new Object();
        animacao.atualizar(passageiro, 0, 0, 0f);
        animacao.manterSomente(Set.of());
        float[] p = animacao.atualizar(passageiro, 2, 2, 0.01f);
        assertEquals(2f, p[0], "voltou a aparecer direto no lugar");
    }

    @Test
    void aproximarFuncionaNosDoisSentidos() {
        assertEquals(0.5f, PosicoesAnimadas.aproximar(0f, 1f, 0.5f));
        assertEquals(-0.5f, PosicoesAnimadas.aproximar(0f, -1f, 0.5f));
        assertEquals(1f, PosicoesAnimadas.aproximar(0.9f, 1f, 0.5f));
    }
}
