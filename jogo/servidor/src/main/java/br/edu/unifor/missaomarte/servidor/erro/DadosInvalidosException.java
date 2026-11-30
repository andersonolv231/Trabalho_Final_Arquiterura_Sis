package br.edu.unifor.missaomarte.servidor.erro;

import java.util.Map;

/** Dados que passaram pelo Bean Validation, mas violam uma regra do servidor (ex.: pontuação impossível). */
public class DadosInvalidosException extends RuntimeException {
    private final Map<String, String> campos;

    public DadosInvalidosException(String campo, String mensagem) {
        super(mensagem);
        this.campos = Map.of(campo, mensagem);
    }

    public Map<String, String> getCampos() {
        return campos;
    }
}
