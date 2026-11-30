package br.edu.unifor.missaomarte.rede;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Leitura e escrita de JSON para conversar com o servidor, sem libGDX (testável sem janela).
 *
 * <p>A escrita escapa aspas, barras e caracteres de controle: uma senha como
 * {@code a"b\c} não quebra a estrutura. O JSON nunca é montado por concatenação
 * de texto sem escape.</p>
 *
 * <p>A leitura devolve {@code Map} (objeto), {@code List} (array), {@code String},
 * {@code Long} ou {@code Double} (número), {@code Boolean} ou {@code null}.</p>
 */
public final class JsonSimples {
    private JsonSimples() {
    }

    // ------------------------------------------------------------------ escrita

    /** Monta um objeto JSON campo a campo. */
    public static final class Objeto {
        private final StringBuilder json = new StringBuilder("{");
        private boolean primeiro = true;

        public Objeto campo(String nome, String valor) {
            separar(nome);
            if (valor == null) {
                json.append("null");
            } else {
                json.append(texto(valor));
            }
            return this;
        }

        public Objeto campo(String nome, long valor) {
            separar(nome);
            json.append(valor);
            return this;
        }

        private void separar(String nome) {
            if (!primeiro) {
                json.append(',');
            }
            primeiro = false;
            json.append(texto(nome)).append(':');
        }

        public String fim() {
            return json.toString() + "}";
        }
    }

    public static Objeto objeto() {
        return new Objeto();
    }

    /** Texto entre aspas, com escape. */
    public static String texto(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    // ------------------------------------------------------------------ leitura

    /** @throws IllegalArgumentException se o texto não for JSON válido */
    public static Object ler(String json) {
        if (json == null) {
            throw new IllegalArgumentException("JSON vazio");
        }
        Leitor leitor = new Leitor(json);
        Object valor = leitor.valor();
        leitor.pularEspacos();
        if (!leitor.fim()) {
            throw leitor.erro("conteúdo depois do fim do JSON");
        }
        return valor;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> lerObjeto(String json) {
        Object valor = ler(json);
        if (!(valor instanceof Map)) {
            throw new IllegalArgumentException("Esperava um objeto JSON");
        }
        return (Map<String, Object>) valor;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> lerLista(String json) {
        Object valor = ler(json);
        if (!(valor instanceof List)) {
            throw new IllegalArgumentException("Esperava uma lista JSON");
        }
        return (List<Object>) valor;
    }

    private static final class Leitor {
        private final String json;
        private int pos;

        Leitor(String json) {
            this.json = json;
        }

        boolean fim() {
            return pos >= json.length();
        }

        IllegalArgumentException erro(String motivo) {
            return new IllegalArgumentException("JSON inválido na posição " + pos + ": " + motivo);
        }

        void pularEspacos() {
            while (!fim() && Character.isWhitespace(json.charAt(pos))) {
                pos++;
            }
        }

        char atual() {
            if (fim()) {
                throw erro("fim inesperado");
            }
            return json.charAt(pos);
        }

        void esperar(char c) {
            pularEspacos();
            if (atual() != c) {
                throw erro("esperava '" + c + "'");
            }
            pos++;
        }

        Object valor() {
            pularEspacos();
            char c = atual();
            if (c == '{') {
                return objeto();
            }
            if (c == '[') {
                return lista();
            }
            if (c == '"') {
                return texto();
            }
            if (c == '-' || Character.isDigit(c)) {
                return numero();
            }
            if (json.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (json.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (json.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw erro("valor inesperado");
        }

        Map<String, Object> objeto() {
            Map<String, Object> mapa = new LinkedHashMap<>();
            esperar('{');
            pularEspacos();
            if (atual() == '}') {
                pos++;
                return mapa;
            }
            do {
                pularEspacos();
                if (atual() != '"') {
                    throw erro("esperava o nome do campo");
                }
                String nome = texto();
                esperar(':');
                mapa.put(nome, valor());
                pularEspacos();
            } while (consumir(','));
            esperar('}');
            return mapa;
        }

        List<Object> lista() {
            List<Object> lista = new ArrayList<>();
            esperar('[');
            pularEspacos();
            if (atual() == ']') {
                pos++;
                return lista;
            }
            do {
                lista.add(valor());
                pularEspacos();
            } while (consumir(','));
            esperar(']');
            return lista;
        }

        boolean consumir(char c) {
            if (!fim() && json.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        String texto() {
            pos++; // aspas de abertura
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = atual();
                pos++;
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char escape = atual();
                pos++;
                switch (escape) {
                    case '"':
                    case '\\':
                    case '/':
                        sb.append(escape);
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'u':
                        if (pos + 4 > json.length()) {
                            throw erro("escape \\u incompleto");
                        }
                        try {
                            sb.append((char) Integer.parseInt(json.substring(pos, pos + 4), 16));
                        } catch (NumberFormatException e) {
                            throw erro("escape \\u inválido");
                        }
                        pos += 4;
                        break;
                    default:
                        throw erro("escape inválido");
                }
            }
        }

        Number numero() {
            int inicio = pos;
            if (atual() == '-') {
                pos++;
            }
            while (!fim() && "0123456789.eE+-".indexOf(json.charAt(pos)) >= 0) {
                pos++;
            }
            String numero = json.substring(inicio, pos);
            try {
                if (numero.contains(".") || numero.contains("e") || numero.contains("E")) {
                    return Double.parseDouble(numero);
                }
                return Long.parseLong(numero);
            } catch (NumberFormatException e) {
                throw erro("número inválido: " + numero);
            }
        }
    }
}
