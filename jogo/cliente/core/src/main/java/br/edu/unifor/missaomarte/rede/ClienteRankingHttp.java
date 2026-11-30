package br.edu.unifor.missaomarte.rede;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Cliente da API REST do servidor (contrato em docs/API.md).
 *
 * <p>Monta as requisições, guarda a sessão em memória e interpreta as respostas.
 * Quem envia é o {@link TransporteHttp}: no jogo, o {@link TransporteGdx}
 * (assíncrono); nos testes, um transporte falso. Por isso esta classe não
 * importa libGDX e é testada sem rede.</p>
 *
 * <p>Falhas tratadas: servidor desligado ou inalcançável ("não foi possível
 * conectar"), erros no formato padrão ({@code ErroResposta}), resposta que não é
 * JSON e 401 em rota protegida (a sessão é descartada e o jogo volta a ser convidado).</p>
 */
public class ClienteRankingHttp implements ClienteRanking {
    private static final String JSON = "application/json";

    private final TransporteHttp transporte;
    private ConfiguracaoServidor configuracao;
    private Sessao sessao;

    public ClienteRankingHttp(ConfiguracaoServidor configuracao, TransporteHttp transporte) {
        this.configuracao = configuracao;
        this.transporte = transporte;
    }

    @Override
    public boolean autenticado() {
        return sessao != null;
    }

    @Override
    public String usuarioLogado() {
        return sessao == null ? null : sessao.getUsuario();
    }

    @Override
    public void cadastrar(String usuario, String senha, Resposta<Void> resposta) {
        enviar("POST", "/api/jogadores", ConversorJson.credenciais(usuario, senha), false, resposta, corpo -> null,
                () -> entrar(usuario, senha, resposta));
    }

    @Override
    public void entrar(String usuario, String senha, Resposta<Void> resposta) {
        enviar("POST", "/api/autenticacao/login", ConversorJson.credenciais(usuario, senha), false, resposta,
                corpo -> {
                    sessao = ConversorJson.lerSessao(corpo);
                    return null;
                }, null);
    }

    @Override
    public void sair() {
        if (sessao == null) {
            return;
        }
        Sessao anterior = sessao;
        sessao = null;
        Map<String, String> cabecalhos = new LinkedHashMap<>();
        cabecalhos.put("Authorization", "Bearer " + anterior.getToken());
        // Melhor esforço: mesmo que o servidor esteja fora, a sessão local já foi descartada.
        transporte.enviar(new PedidoHttp("POST", configuracao.endpoint("/api/autenticacao/sair"), cabecalhos, null),
                new TransporteHttp.Retorno() {
                    @Override
                    public void resposta(int status, String corpo) {
                    }

                    @Override
                    public void falhaDeConexao(String motivo) {
                    }
                });
    }

    @Override
    public void enviarPartida(PartidaConcluida partida, Resposta<Void> resposta) {
        enviar("POST", "/api/partidas", ConversorJson.partida(partida), true, resposta, corpo -> null, null);
    }

    @Override
    public void buscarRankingGlobal(Resposta<List<ItemRankingGlobal>> resposta) {
        enviar("GET", "/api/ranking?limite=10", null, false, resposta, ConversorJson::lerRanking, null);
    }

    @Override
    public void buscarHistorico(Resposta<List<ItemHistorico>> resposta) {
        enviar("GET", "/api/partidas/minhas?limite=10", null, true, resposta, ConversorJson::lerHistorico, null);
    }

    @Override
    public void verificarServidor(Resposta<Void> resposta) {
        enviar("GET", "/actuator/health", null, false, resposta, corpo -> null, null);
    }

    @Override
    public String enderecoServidor() {
        return configuracao.getUrlBase();
    }

    @Override
    public void alterarServidor(ConfiguracaoServidor novaConfiguracao) {
        this.configuracao = novaConfiguracao;
        this.sessao = null;
    }

    /**
     * Envia e trata a resposta.
     *
     * @param autenticada se a rota exige token (sem sessão, falha sem chamar a rede)
     * @param conversor   transforma o corpo de sucesso no valor da resposta
     * @param depois      se não for {@code null}, roda no lugar de {@code resposta.sucesso}
     */
    private <T> void enviar(String metodo, String caminho, String corpo, boolean autenticada, Resposta<T> resposta,
                            Function<String, T> conversor, Runnable depois) {
        Map<String, String> cabecalhos = new LinkedHashMap<>();
        cabecalhos.put("Accept", JSON);
        if (corpo != null) {
            cabecalhos.put("Content-Type", JSON);
        }
        if (autenticada) {
            if (sessao == null) {
                resposta.falha("Entre na sua conta primeiro.");
                return;
            }
            cabecalhos.put("Authorization", "Bearer " + sessao.getToken());
        }
        String endereco = configuracao.getUrlBase();
        transporte.enviar(new PedidoHttp(metodo, configuracao.endpoint(caminho), cabecalhos, corpo),
                new TransporteHttp.Retorno() {
                    @Override
                    public void resposta(int status, String corpoResposta) {
                        if (status >= 200 && status < 300) {
                            T valor;
                            try {
                                valor = conversor.apply(corpoResposta);
                            } catch (IllegalArgumentException e) {
                                resposta.falha("Resposta inesperada do servidor.");
                                return;
                            }
                            if (depois != null) {
                                depois.run();
                            } else {
                                resposta.sucesso(valor);
                            }
                            return;
                        }
                        if (status == 401 && autenticada) {
                            sessao = null;
                        }
                        resposta.falha(ConversorJson.mensagemDeErro(status, corpoResposta));
                    }

                    @Override
                    public void falhaDeConexao(String motivo) {
                        resposta.falha("Não foi possível conectar ao servidor em " + endereco + ".");
                    }
                });
    }
}
