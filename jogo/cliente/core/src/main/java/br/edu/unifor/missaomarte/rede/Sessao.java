package br.edu.unifor.missaomarte.rede;

/**
 * Jogador logado: nome e token devolvidos pelo login.
 *
 * <p>Fica só na memória (não é gravada em arquivo). O {@code toString} esconde
 * o token para ele não aparecer em log.</p>
 */
public final class Sessao {
    private final String usuario;
    private final String token;
    private final String expiraEm;

    public Sessao(String usuario, String token, String expiraEm) {
        if (usuario == null || usuario.isBlank() || token == null || token.isBlank()) {
            throw new IllegalArgumentException("Sessão sem usuário ou token");
        }
        this.usuario = usuario;
        this.token = token;
        this.expiraEm = expiraEm;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getToken() {
        return token;
    }

    public String getExpiraEm() {
        return expiraEm;
    }

    @Override
    public String toString() {
        return "Sessao[usuario=" + usuario + ", token=***, expiraEm=" + expiraEm + "]";
    }
}
