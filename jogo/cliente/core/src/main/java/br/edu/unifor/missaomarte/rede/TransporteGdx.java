package br.edu.unifor.missaomarte.rede;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.net.HttpRequestBuilder;
import java.util.Map;

/**
 * Transporte real com {@code Gdx.net.sendHttpRequest}, que funciona no desktop e no Android.
 *
 * <p>A chamada não bloqueia: {@code sendHttpRequest} volta na hora e a resposta
 * chega em outra thread. Por isso o corpo é lido ali e o retorno é entregue à
 * thread do jogo com {@code Gdx.app.postRunnable}. A tela nunca trava esperando o servidor.</p>
 */
public class TransporteGdx implements TransporteHttp {
    private static final int TEMPO_LIMITE_MS = 6000;

    @Override
    public void enviar(PedidoHttp pedido, Retorno retorno) {
        HttpRequestBuilder construtor = new HttpRequestBuilder().newRequest()
                .method(pedido.getMetodo())
                .url(pedido.getUrl())
                .timeout(TEMPO_LIMITE_MS);
        for (Map.Entry<String, String> cabecalho : pedido.getCabecalhos().entrySet()) {
            construtor.header(cabecalho.getKey(), cabecalho.getValue());
        }
        if (pedido.getCorpo() != null) {
            construtor.content(pedido.getCorpo());
        }
        HttpRequest requisicao = construtor.build();

        Gdx.net.sendHttpRequest(requisicao, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse resposta) {
                int status = resposta.getStatus().getStatusCode();
                String corpo = resposta.getResultAsString();
                Gdx.app.postRunnable(() -> retorno.resposta(status, corpo == null ? "" : corpo));
            }

            @Override
            public void failed(Throwable erro) {
                String motivo = erro == null ? "erro de conexão" : erro.getClass().getSimpleName();
                Gdx.app.postRunnable(() -> retorno.falhaDeConexao(motivo));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> retorno.falhaDeConexao("requisição cancelada"));
            }
        });
    }
}
