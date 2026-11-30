package br.edu.unifor.missaomarte.lwjgl3;

import br.edu.unifor.missaomarte.grafico.MissaoMarteJogo;
import br.edu.unifor.missaomarte.rede.ClienteRankingHttp;
import br.edu.unifor.missaomarte.rede.ConfiguracaoServidor;
import br.edu.unifor.missaomarte.rede.TransporteGdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public final class Lwjgl3Launcher {

    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Missão Marte Unifor");
        configuracao.setWindowedMode(1100, 760);
        configuracao.setWindowSizeLimits(800, 560, -1, -1);
        configuracao.useVsync(true);
        configuracao.setForegroundFPS(60);
        // O endereço vem de -Dmissaomarte.servidor (padrão http://localhost:8080) ou da tela "Servidor".
        ClienteRankingHttp cliente = new ClienteRankingHttp(ConfiguracaoServidor.doSistema(), new TransporteGdx());
        new Lwjgl3Application(new MissaoMarteJogo(cliente), configuracao);
    }
}
