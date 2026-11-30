package br.edu.unifor.missaomarte.grafico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoJogo;
import org.junit.jupiter.api.Test;

class FormularioNovaPartidaTest {

    @Test
    void comecaComValoresPadrao() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        assertEquals("", f.getNome());
        assertEquals(Dificuldade.MEDIO, f.getDificuldade());
        assertEquals(FormularioNovaPartida.TAMANHO_PADRAO_MAPA, f.getTamanhoMapa());
        assertEquals(ModoJogo.CLASSICO, f.getModo());
        assertFalse(f.isNomeFixo());
    }

    @Test
    void aceitaLetrasComAcentoNumerosEPontuacaoSimples() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        for (char c : "João-2.b_".toCharArray()) {
            assertTrue(f.digitar(c), "deveria aceitar " + c);
        }
        assertEquals("João-2.b_", f.getNome());
    }

    @Test
    void recusaCaracteresEspeciaisEEspacosRepetidos() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        assertFalse(f.digitar(' '), "espaço no começo");
        assertFalse(f.digitar('"'));
        assertFalse(f.digitar('\\'));
        assertFalse(f.digitar('\n'));
        f.digitar('A');
        assertTrue(f.digitar(' '));
        assertFalse(f.digitar(' '), "dois espaços seguidos");
        assertEquals("A", f.getNome(), "espaço final é removido");
    }

    @Test
    void limitaOTamanhoDoNomeEApaga() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        for (int i = 0; i < 30; i++) {
            f.digitar('x');
        }
        assertEquals(FormularioNovaPartida.TAMANHO_MAXIMO_NOME, f.getNome().length());
        f.apagar();
        assertEquals(FormularioNovaPartida.TAMANHO_MAXIMO_NOME - 1, f.getNome().length());
        new FormularioNovaPartida().apagar(); // apagar vazio não falha
    }

    @Test
    void definirNomeFiltraPelasMesmasRegras() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        f.definirNome("  Ana \"Maria\"  ");
        assertEquals("Ana Maria", f.getNome());
        f.definirNome(null);
        assertEquals("", f.getNome());
    }

    @Test
    void nomeDaContaNaoPodeSerEditado() {
        FormularioNovaPartida f = new FormularioNovaPartida("piloto1");
        assertTrue(f.isNomeFixo());
        assertFalse(f.digitar('x'));
        f.apagar();
        f.definirNome("outro");
        assertEquals("piloto1", f.getNome());
    }

    @Test
    void dificuldadeCircula() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        f.proximaDificuldade();
        assertEquals(Dificuldade.DIFICIL, f.getDificuldade());
        f.proximaDificuldade();
        assertEquals(Dificuldade.FACIL, f.getDificuldade());
        f.dificuldadeAnterior();
        assertEquals(Dificuldade.DIFICIL, f.getDificuldade());
    }

    @Test
    void mapaRespeitaMinimoDaDificuldadeEMaximo() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        for (int i = 0; i < 20; i++) {
            f.diminuirMapa();
        }
        assertEquals(Dificuldade.MEDIO.getTamanhoMinimoMapa(), f.getTamanhoMapa());
        f.escolherDificuldade(Dificuldade.DIFICIL);
        assertTrue(f.getTamanhoMapa() >= Dificuldade.DIFICIL.getTamanhoMinimoMapa(), "sobe para o mínimo");
        for (int i = 0; i < 20; i++) {
            f.aumentarMapa();
        }
        assertEquals(FormularioNovaPartida.TAMANHO_MAXIMO_MAPA, f.getTamanhoMapa());
    }

    @Test
    void alternaModo() {
        FormularioNovaPartida f = new FormularioNovaPartida();
        f.alternarModo();
        assertEquals(ModoJogo.EXPEDICAO, f.getModo());
        f.alternarModo();
        assertEquals(ModoJogo.CLASSICO, f.getModo());
    }
}
