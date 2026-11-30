package br.edu.unifor.missaomarte.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ConfiguracaoServidorTest {

    @Test
    void normalizaEnderecosValidos() {
        assertEquals("http://localhost:8080", ConfiguracaoServidor.normalizar("http://localhost:8080/"));
        assertEquals("https://missao.exemplo.com", ConfiguracaoServidor.normalizar("  https://missao.exemplo.com  "));
        assertEquals("http://192.168.0.10:8080", ConfiguracaoServidor.normalizar("http://192.168.0.10:8080"));
        assertEquals("http://localhost:8080/api/ranking",
                new ConfiguracaoServidor("http://localhost:8080").endpoint("api/ranking"));
    }

    @Test
    void recusaEnderecosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar(""));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar(null));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar("192.168.0.10:8080"));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar("http://"));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar("http://host:porta"));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar("http://host:70000"));
        assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.normalizar("http://meu host"));
    }
}
