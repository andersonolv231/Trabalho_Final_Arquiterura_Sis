package br.edu.unifor.missaomarte.android;

import android.os.Bundle;
import br.edu.unifor.missaomarte.grafico.MissaoMarteJogo;
import br.edu.unifor.missaomarte.rede.ClienteRankingHttp;
import br.edu.unifor.missaomarte.rede.ConfiguracaoServidor;
import br.edu.unifor.missaomarte.rede.TransporteGdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

public class AndroidLauncher extends AndroidApplication {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration configuracao = new AndroidApplicationConfiguration();
        configuracao.useImmersiveMode = true;
        // Padrão: o computador que roda o emulador. Num celular de verdade, configure na tela "Servidor".
        ClienteRankingHttp cliente = new ClienteRankingHttp(
                new ConfiguracaoServidor(ConfiguracaoServidor.PADRAO_ANDROID), new TransporteGdx());
        initialize(new MissaoMarteJogo(cliente), configuracao);
    }
}
