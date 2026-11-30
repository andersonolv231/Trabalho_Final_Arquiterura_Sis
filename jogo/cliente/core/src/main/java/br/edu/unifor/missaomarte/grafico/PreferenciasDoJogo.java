package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.repository.ArmazemDeTexto;
import com.badlogic.gdx.Preferences;

/**
 * Configurações guardadas no aparelho com as {@link Preferences} da libGDX
 * (no Android, as SharedPreferences do app; no desktop, um arquivo na pasta do usuário).
 *
 * <p>Guarda só o endereço do servidor e, no Android, o ranking local. Senha e
 * token nunca são gravados.</p>
 */
public class PreferenciasDoJogo {
    private static final String CHAVE_SERVIDOR = "servidor";
    private static final String CHAVE_RANKING = "ranking";

    private final Preferences preferencias;

    public PreferenciasDoJogo(Preferences preferencias) {
        this.preferencias = preferencias;
    }

    /** @return o endereço salvo ou {@code null} */
    public String enderecoServidor() {
        String valor = preferencias.getString(CHAVE_SERVIDOR, "");
        return valor.isBlank() ? null : valor;
    }

    public void salvarEnderecoServidor(String endereco) {
        preferencias.putString(CHAVE_SERVIDOR, endereco);
        preferencias.flush();
    }

    public void esquecerEnderecoServidor() {
        preferencias.remove(CHAVE_SERVIDOR);
        preferencias.flush();
    }

    /** Armazém do ranking local usado no Android (veja {@code RankingEmTexto}). */
    public ArmazemDeTexto armazemDoRanking() {
        return new ArmazemDeTexto() {
            @Override
            public String ler() {
                String valor = preferencias.getString(CHAVE_RANKING, "");
                return valor.isEmpty() ? null : valor;
            }

            @Override
            public void gravar(String texto) {
                preferencias.putString(CHAVE_RANKING, texto);
                preferencias.flush();
            }

            @Override
            public void apagar() {
                preferencias.remove(CHAVE_RANKING);
                preferencias.flush();
            }
        };
    }
}
