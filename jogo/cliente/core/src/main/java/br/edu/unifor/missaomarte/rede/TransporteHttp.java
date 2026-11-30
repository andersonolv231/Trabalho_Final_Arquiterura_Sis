package br.edu.unifor.missaomarte.rede;

/**
 * Porta de saída para a rede (padrão Port and Adapter).
 *
 * <p>O {@link ClienteRankingHttp} decide <i>o que</i> pedir e como interpretar a
 * resposta; o transporte só envia. No jogo, o adaptador é o {@link TransporteGdx}
 * ({@code Gdx.net}, assíncrono). Nos testes, um transporte falso responde na hora,
 * sem rede e sem janela.</p>
 *
 * <p>Contrato: o retorno é sempre chamado na thread do jogo (a de renderização).</p>
 */
public interface TransporteHttp {

    void enviar(PedidoHttp pedido, Retorno retorno);

    interface Retorno {
        /** O servidor respondeu (qualquer código HTTP). */
        void resposta(int status, String corpo);

        /** Não houve resposta: servidor desligado, endereço errado, sem rede ou tempo esgotado. */
        void falhaDeConexao(String motivo);
    }
}
