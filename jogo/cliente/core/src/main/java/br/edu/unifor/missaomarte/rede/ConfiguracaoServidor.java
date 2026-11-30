package br.edu.unifor.missaomarte.rede;

/**
 * Endereço do servidor. Vem de {@code -Dmissaomarte.servidor=...} no desktop,
 * ou da tela "Servidor" do jogo (gravado nas preferências), e nunca contém segredos.
 */
public final class ConfiguracaoServidor {
    public static final String PROPRIEDADE = "missaomarte.servidor";
    public static final String PADRAO = "http://localhost:8080";
    /** No emulador do Android, 10.0.2.2 é o computador que roda o emulador. */
    public static final String PADRAO_ANDROID = "http://10.0.2.2:8080";

    private final String urlBase;

    public ConfiguracaoServidor(String urlBase) {
        this.urlBase = normalizar(urlBase);
    }

    public static ConfiguracaoServidor doSistema() {
        return new ConfiguracaoServidor(System.getProperty(PROPRIEDADE, PADRAO));
    }

    /**
     * Valida e normaliza o endereço digitado: exige http:// ou https://, um host,
     * sem espaços; tira a barra do fim.
     *
     * @throws IllegalArgumentException com a mensagem para mostrar ao jogador
     */
    public static String normalizar(String endereco) {
        if (endereco == null || endereco.isBlank()) {
            throw new IllegalArgumentException("Informe o endereço do servidor");
        }
        String url = endereco.trim();
        if (url.contains(" ")) {
            throw new IllegalArgumentException("O endereço não pode ter espaços");
        }
        String semEsquema;
        if (url.regionMatches(true, 0, "http://", 0, 7)) {
            semEsquema = url.substring(7);
        } else if (url.regionMatches(true, 0, "https://", 0, 8)) {
            semEsquema = url.substring(8);
        } else {
            throw new IllegalArgumentException("Comece com http:// ou https://");
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
            semEsquema = semEsquema.substring(0, Math.max(0, semEsquema.length() - 1));
        }
        String host = semEsquema.split("[:/]", 2)[0];
        if (host.isEmpty()) {
            throw new IllegalArgumentException("Falta o endereço (IP ou nome) do servidor");
        }
        int doisPontos = semEsquema.indexOf(':');
        if (doisPontos >= 0) {
            String porta = semEsquema.substring(doisPontos + 1).split("/", 2)[0];
            try {
                int numero = Integer.parseInt(porta);
                if (numero < 1 || numero > 65535) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Porta inválida: " + porta);
            }
        }
        return url;
    }

    public String getUrlBase() {
        return urlBase;
    }

    public String endpoint(String caminho) {
        return urlBase + (caminho.startsWith("/") ? caminho : "/" + caminho);
    }
}
