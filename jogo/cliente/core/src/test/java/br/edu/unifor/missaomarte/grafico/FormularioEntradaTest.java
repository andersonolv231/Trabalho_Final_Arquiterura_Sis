package br.edu.unifor.missaomarte.grafico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.grafico.FormularioEntrada.Campo;
import br.edu.unifor.missaomarte.grafico.FormularioEntrada.Modo;
import org.junit.jupiter.api.Test;

class FormularioEntradaTest {

    private static void digitar(FormularioEntrada f, String texto) {
        for (char c : texto.toCharArray()) {
            f.digitar(c);
        }
    }

    @Test
    void usuarioAceitaSoOsCaracteresDoServidor() {
        FormularioEntrada f = new FormularioEntrada();
        assertTrue(f.digitar('a'));
        assertTrue(f.digitar('.'));
        assertTrue(f.digitar('_'));
        assertFalse(f.digitar(' '));
        assertFalse(f.digitar('ç'));
        assertFalse(f.digitar('"'));
        assertEquals("a._", f.getUsuario());
    }

    @Test
    void senhaAceitaQualquerCaractereVisivelEApareceMascarada() {
        FormularioEntrada f = new FormularioEntrada();
        f.trocarCampo();
        assertEquals(Campo.SENHA, f.getCampo());
        digitar(f, "a\"b\\ ç");
        assertFalse(f.digitar('\n'));
        assertEquals("a\"b\\ ç", f.getSenha());
        assertEquals("******", f.senhaMascarada());
        assertFalse(f.toString().contains("a\"b"), "senha fora do toString");
    }

    @Test
    void limitesDeTamanho() {
        FormularioEntrada f = new FormularioEntrada();
        digitar(f, "x".repeat(40));
        assertEquals(FormularioEntrada.USUARIO_MAXIMO, f.getUsuario().length());
        f.trocarCampo();
        digitar(f, "y".repeat(100));
        assertEquals(FormularioEntrada.SENHA_MAXIMA, f.getSenha().length());
    }

    @Test
    void apagaNoCampoAtivo() {
        FormularioEntrada f = new FormularioEntrada();
        digitar(f, "igor");
        f.trocarCampo();
        digitar(f, "123");
        f.apagar();
        assertEquals("12", f.getSenha());
        f.trocarCampo();
        f.apagar();
        assertEquals("igo", f.getUsuario());
    }

    @Test
    void validacaoDeEntrarECriarConta() {
        FormularioEntrada f = new FormularioEntrada();
        assertEquals("Informe o usuário.", f.validar());
        digitar(f, "ab");
        assertEquals("Informe a senha.", f.validar());
        f.trocarCampo();
        digitar(f, "123");
        assertNull(f.validar(), "para entrar, só precisa preencher");
        f.alternarModo();
        assertEquals(Modo.CRIAR_CONTA, f.getModo());
        assertTrue(f.validar().startsWith("O usuário deve ter"));
        f.trocarCampo();
        f.digitar('c');
        assertTrue(f.validar().startsWith("A senha deve ter"));
        f.trocarCampo();
        digitar(f, "456");
        assertNull(f.validar());
    }

    @Test
    void definirPelaCaixaDeTextoFiltraEPreservaOCampoAtivo() {
        FormularioEntrada f = new FormularioEntrada();
        f.definir(Campo.SENHA, "segredo\n123");
        f.definir(Campo.USUARIO, "Igor Andrade!");
        assertEquals("IgorAndrade", f.getUsuario());
        assertEquals("segredo123", f.getSenha());
        assertEquals(Campo.USUARIO, f.getCampo());
        f.limparSenha();
        assertEquals("", f.getSenha());
    }
}
