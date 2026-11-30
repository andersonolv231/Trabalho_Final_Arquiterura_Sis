package br.edu.unifor.missaomarte.rede;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Uma requisição HTTP já montada. O {@code toString} esconde o cabeçalho Authorization. */
public final class PedidoHttp {
    private final String metodo;
    private final String url;
    private final Map<String, String> cabecalhos;
    private final String corpo;

    public PedidoHttp(String metodo, String url, Map<String, String> cabecalhos, String corpo) {
        this.metodo = metodo;
        this.url = url;
        this.cabecalhos = Collections.unmodifiableMap(new LinkedHashMap<>(cabecalhos));
        this.corpo = corpo;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getUrl() {
        return url;
    }

    public Map<String, String> getCabecalhos() {
        return cabecalhos;
    }

    /** @return o corpo JSON ou {@code null} (GET) */
    public String getCorpo() {
        return corpo;
    }

    @Override
    public String toString() {
        return metodo + " " + url + (cabecalhos.containsKey("Authorization") ? " [com token]" : "");
    }
}
