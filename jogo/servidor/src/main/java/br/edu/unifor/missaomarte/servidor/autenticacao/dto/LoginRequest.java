package br.edu.unifor.missaomarte.servidor.autenticacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "informe o usuário")
        @Size(max = 30, message = "o usuário deve ter no máximo 30 caracteres")
        String usuario,

        @NotBlank(message = "informe a senha")
        @Size(max = 72, message = "a senha deve ter no máximo 72 caracteres")
        String senha) {

    @Override
    public String toString() {
        return "LoginRequest[usuario=" + usuario + ", senha=***]";
    }
}
