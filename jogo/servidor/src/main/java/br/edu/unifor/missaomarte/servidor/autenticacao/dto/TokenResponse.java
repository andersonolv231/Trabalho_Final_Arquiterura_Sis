package br.edu.unifor.missaomarte.servidor.autenticacao.dto;

import java.time.Instant;

public record TokenResponse(String token, Instant expiraEm, String usuario) {

    @Override
    public String toString() {
        return "TokenResponse[token=***, expiraEm=" + expiraEm + ", usuario=" + usuario + "]";
    }
}
