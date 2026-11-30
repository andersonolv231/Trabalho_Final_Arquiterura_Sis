package br.edu.unifor.missaomarte.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JsonSimplesTest {

    @Test
    void escreveObjetoComNumerosSemAspasInclusiveNegativos() {
        String json = JsonSimples.objeto().campo("nome", "Igor").campo("pontos", -5).campo("vazio", null).fim();
        assertEquals("{\"nome\":\"Igor\",\"pontos\":-5,\"vazio\":null}", json);
    }

    @Test
    void aspasEBarrasNaSenhaNaoQuebramAEstrutura() {
        String senha = "a\"b\\c\n}";
        String json = ConversorJson.credenciais("piloto", senha);
        Map<String, Object> lido = JsonSimples.lerObjeto(json);
        assertEquals(senha, lido.get("senha"));
        assertEquals(2, lido.size());
    }

    @Test
    void caracteresDeControleViramEscapeUnicode() {
        assertEquals("\"\\u0001\"", JsonSimples.texto("\u0001"));
        assertEquals("\u0001", JsonSimples.ler("\"\\u0001\""));
    }

    @Test
    void leTiposBasicos() {
        Map<String, Object> o = JsonSimples.lerObjeto(
                "{ \"a\": 1, \"b\": -2.5, \"c\": true, \"d\": null, \"e\": [1, \"x\"], \"f\": {}, \"g\": \"á\\u00e9\" }");
        assertEquals(1L, o.get("a"));
        assertEquals(-2.5, o.get("b"));
        assertEquals(Boolean.TRUE, o.get("c"));
        assertNull(o.get("d"));
        assertEquals(List.of(1L, "x"), o.get("e"));
        assertTrue(((Map<?, ?>) o.get("f")).isEmpty());
        assertEquals("áé", o.get("g"));
    }

    @Test
    void listaVazia() {
        assertTrue(JsonSimples.lerLista("[ ]").isEmpty());
    }

    @Test
    void recusaJsonInvalido() {
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.ler("{\"a\":"));
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.ler("<html>erro</html>"));
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.ler("{} lixo"));
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.ler(null));
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.lerObjeto("[]"));
        assertThrows(IllegalArgumentException.class, () -> JsonSimples.lerLista("{}"));
    }
}
