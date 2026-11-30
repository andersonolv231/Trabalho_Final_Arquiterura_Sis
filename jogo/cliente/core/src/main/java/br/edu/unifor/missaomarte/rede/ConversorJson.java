package br.edu.unifor.missaomarte.rede;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Converte os dados do jogo para o JSON da API e o JSON da API para objetos do cliente.
 *
 * <p>É o "adaptador" entre o contrato do servidor (docs/API.md) e o cliente:
 * se um campo da API mudar, só esta classe muda. Não usa libGDX.</p>
 */
public final class ConversorJson {
    private ConversorJson() {
    }

    public static String credenciais(String usuario, String senha) {
        return JsonSimples.objeto().campo("usuario", usuario).campo("senha", senha).fim();
    }

    public static String partida(PartidaConcluida p) {
        return JsonSimples.objeto()
                .campo("pontuacao", p.getPontuacao())
                .campo("dificuldade", p.getDificuldade())
                .campo("modo", p.getModo())
                .campo("passageirosResgatados", p.getPassageirosResgatados())
                .campo("duracaoSegundos", p.getDuracaoSegundos())
                .campo("resultado", p.getResultado())
                .fim();
    }

    /** @throws IllegalArgumentException se faltar o token ou o usuário */
    public static Sessao lerSessao(String json) {
        Map<String, Object> objeto = JsonSimples.lerObjeto(json);
        return new Sessao(texto(objeto, "usuario"), texto(objeto, "token"), textoOpcional(objeto, "expiraEm"));
    }

    public static List<ItemRankingGlobal> lerRanking(String json) {
        List<ItemRankingGlobal> itens = new ArrayList<>();
        for (Object elemento : JsonSimples.lerLista(json)) {
            Map<String, Object> o = objeto(elemento);
            itens.add(new ItemRankingGlobal((int) numero(o, "posicao"), texto(o, "usuario"),
                    (int) numero(o, "pontuacao"), texto(o, "dificuldade"), textoOpcional(o, "modo")));
        }
        return itens;
    }

    public static List<ItemHistorico> lerHistorico(String json) {
        List<ItemHistorico> itens = new ArrayList<>();
        for (Object elemento : JsonSimples.lerLista(json)) {
            Map<String, Object> o = objeto(elemento);
            itens.add(new ItemHistorico(textoOpcional(o, "data"), texto(o, "resultado"), texto(o, "dificuldade"),
                    textoOpcional(o, "modo"), (int) numero(o, "pontuacao"), numero(o, "duracaoSegundos")));
        }
        return itens;
    }

    /**
     * Mensagem para mostrar ao jogador a partir de uma resposta de erro.
     *
     * <p>Usa o primeiro erro de campo ou a {@code mensagem} do formato padrão
     * ({@code ErroResposta}). Se o corpo não for desse formato, usa um texto
     * fixo por código HTTP: o corpo bruto nunca aparece na tela.</p>
     */
    public static String mensagemDeErro(int status, String corpo) {
        try {
            Map<String, Object> erro = JsonSimples.lerObjeto(corpo);
            Object campos = erro.get("campos");
            if (campos instanceof Map && !((Map<?, ?>) campos).isEmpty()) {
                Object primeiro = ((Map<?, ?>) campos).values().iterator().next();
                if (primeiro instanceof String && !((String) primeiro).isBlank()) {
                    return (String) primeiro;
                }
            }
            Object mensagem = erro.get("mensagem");
            if (mensagem instanceof String && !((String) mensagem).isBlank()) {
                return (String) mensagem;
            }
        } catch (IllegalArgumentException naoEJsonDeErro) {
            // usa o texto padrão abaixo
        }
        return mensagemPadrao(status);
    }

    public static String mensagemPadrao(int status) {
        if (status == 401) {
            return "Sessão inválida ou expirada. Entre novamente.";
        }
        if (status == 409) {
            return "Esse usuário já existe.";
        }
        if (status >= 500) {
            return "O servidor teve um problema. Tente de novo mais tarde.";
        }
        if (status == 404) {
            return "Endereço não encontrado no servidor. Confira o endereço configurado.";
        }
        return "O servidor recusou a requisição (código " + status + ").";
    }

    private static Map<String, Object> objeto(Object valor) {
        if (!(valor instanceof Map)) {
            throw new IllegalArgumentException("Esperava um objeto JSON na lista");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> mapa = (Map<String, Object>) valor;
        return mapa;
    }

    private static String texto(Map<String, Object> o, String campo) {
        Object valor = o.get(campo);
        if (!(valor instanceof String)) {
            throw new IllegalArgumentException("Campo de texto ausente: " + campo);
        }
        return (String) valor;
    }

    private static String textoOpcional(Map<String, Object> o, String campo) {
        Object valor = o.get(campo);
        return valor instanceof String ? (String) valor : null;
    }

    private static long numero(Map<String, Object> o, String campo) {
        Object valor = o.get(campo);
        if (!(valor instanceof Number)) {
            throw new IllegalArgumentException("Campo numérico ausente: " + campo);
        }
        return ((Number) valor).longValue();
    }
}
