package br.edu.unifor.missaomarte.servidor.autenticacao;

/** Quem fez a requisição, colocado na requisição pelo {@link AutenticacaoInterceptor}. */
public record JogadorAutenticado(Long id, String usuario) {
    public static final String ATRIBUTO = "missaomarte.jogadorAutenticado";
}
