package br.edu.unifor.missaomarte.grafico;

/**
 * Formulário de entrar ou criar conta, sem libGDX.
 *
 * <p>Valida no cliente as mesmas regras do servidor (para avisar cedo), mas só
 * o servidor é confiável. A senha aparece mascarada e o {@code toString} não a mostra.</p>
 */
public final class FormularioEntrada {
    public static final int USUARIO_MINIMO = 3;
    public static final int USUARIO_MAXIMO = 30;
    public static final int SENHA_MINIMA = 6;
    public static final int SENHA_MAXIMA = 72;

    public enum Campo { USUARIO, SENHA }

    public enum Modo { ENTRAR, CRIAR_CONTA }

    private final StringBuilder usuario = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private Campo campo = Campo.USUARIO;
    private Modo modo = Modo.ENTRAR;

    public static boolean aceitoNoUsuario(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                || c == '.' || c == '-' || c == '_';
    }

    public static boolean aceitoNaSenha(char c) {
        return c >= 0x20 && c != 0x7f;
    }

    public boolean digitar(char c) {
        if (campo == Campo.USUARIO) {
            if (!aceitoNoUsuario(c) || usuario.length() >= USUARIO_MAXIMO) {
                return false;
            }
            usuario.append(c);
            return true;
        }
        if (!aceitoNaSenha(c) || senha.length() >= SENHA_MAXIMA) {
            return false;
        }
        senha.append(c);
        return true;
    }

    public void apagar() {
        StringBuilder alvo = campo == Campo.USUARIO ? usuario : senha;
        if (alvo.length() > 0) {
            alvo.deleteCharAt(alvo.length() - 1);
        }
    }

    public void trocarCampo() {
        campo = campo == Campo.USUARIO ? Campo.SENHA : Campo.USUARIO;
    }

    public void selecionar(Campo novo) {
        campo = novo;
    }

    public void alternarModo() {
        modo = modo == Modo.ENTRAR ? Modo.CRIAR_CONTA : Modo.ENTRAR;
    }

    /** Texto vindo da caixa de diálogo do sistema (Android): filtrado pelas mesmas regras. */
    public void definir(Campo alvo, String texto) {
        Campo anterior = campo;
        campo = alvo;
        (alvo == Campo.USUARIO ? usuario : senha).setLength(0);
        if (texto != null) {
            for (char c : texto.toCharArray()) {
                digitar(c);
            }
        }
        campo = anterior;
    }

    /** @return {@code null} se estiver tudo certo, ou a mensagem para o jogador */
    public String validar() {
        if (usuario.length() == 0) {
            return "Informe o usuário.";
        }
        if (senha.length() == 0) {
            return "Informe a senha.";
        }
        if (modo == Modo.CRIAR_CONTA) {
            if (usuario.length() < USUARIO_MINIMO) {
                return "O usuário deve ter de " + USUARIO_MINIMO + " a " + USUARIO_MAXIMO + " caracteres.";
            }
            if (senha.length() < SENHA_MINIMA) {
                return "A senha deve ter de " + SENHA_MINIMA + " a " + SENHA_MAXIMA + " caracteres.";
            }
        }
        return null;
    }

    public String senhaMascarada() {
        return "*".repeat(senha.length());
    }

    public String getUsuario() {
        return usuario.toString();
    }

    /** Usado só para enviar ao servidor. Nunca mostre nem registre em log. */
    public String getSenha() {
        return senha.toString();
    }

    public Campo getCampo() {
        return campo;
    }

    public Modo getModo() {
        return modo;
    }

    /** Depois de enviar, a senha sai da memória do formulário. */
    public void limparSenha() {
        senha.setLength(0);
    }

    @Override
    public String toString() {
        return "FormularioEntrada[usuario=" + usuario + ", senha=***, modo=" + modo + "]";
    }
}
