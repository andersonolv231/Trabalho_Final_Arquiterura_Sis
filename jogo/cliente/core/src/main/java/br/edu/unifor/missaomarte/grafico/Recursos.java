package br.edu.unifor.missaomarte.grafico;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import java.util.HashMap;
import java.util.Map;

/**
 * Imagens e sons do jogo, carregados uma vez pelo {@link com.badlogic.gdx.assets.AssetManager}
 * e liberados juntos em {@link #dispose()}.
 *
 * <p>Se um arquivo não existir, o jogo continua: a tela desenha a forma colorida
 * no lugar da imagem e o som é ignorado. {@code -Dmissaomarte.semaudio=true}
 * desliga o áudio (útil em máquina sem placa de som); a tecla M alterna o som.</p>
 */
public class Recursos {
    private static final Map<Character, String> IMAGENS = Map.of(
            '@', "imagens/nave.png",
            'P', "imagens/professor.png",
            'E', "imagens/engenheiro.png",
            'T', "imagens/astronauta.png",
            '#', "imagens/asteroide.png",
            'X', "imagens/inimigo.png",
            'L', "imagens/plataforma.png",
            'F', "imagens/combustivel.png");

    private final AssetManager gerenciador = new AssetManager();
    private final Map<Character, Texture> texturas = new HashMap<>();
    private final Map<Som, Sound> sons = new HashMap<>();
    private final boolean audioDisponivel;
    private boolean somLigado;

    public Recursos() {
        audioDisponivel = !Boolean.getBoolean("missaomarte.semaudio");
        somLigado = audioDisponivel;
        for (String arquivo : IMAGENS.values()) {
            carregarSeExistir(arquivo, Texture.class);
        }
        if (audioDisponivel) {
            for (Som som : Som.values()) {
                carregarSeExistir(som.getArquivo(), Sound.class);
            }
        }
        gerenciador.finishLoading();

        for (Map.Entry<Character, String> imagem : IMAGENS.entrySet()) {
            if (gerenciador.isLoaded(imagem.getValue(), Texture.class)) {
                Texture textura = gerenciador.get(imagem.getValue(), Texture.class);
                textura.setFilter(TextureFilter.Linear, TextureFilter.Linear);
                texturas.put(imagem.getKey(), textura);
            }
        }
        for (Som som : Som.values()) {
            if (gerenciador.isLoaded(som.getArquivo(), Sound.class)) {
                sons.put(som, gerenciador.get(som.getArquivo(), Sound.class));
            }
        }
    }

    private <T> void carregarSeExistir(String arquivo, Class<T> tipo) {
        if (Gdx.files.internal(arquivo).exists()) {
            gerenciador.load(arquivo, tipo);
        } else {
            Gdx.app.log("MissaoMarte", "Recurso ausente, usando alternativa: " + arquivo);
        }
    }

    /** @return a imagem do símbolo ou {@code null} se ela não existir */
    public Texture textura(char simbolo) {
        return texturas.get(simbolo);
    }

    public void tocar(Som som) {
        Sound sound = sons.get(som);
        if (somLigado && sound != null) {
            sound.play(0.6f);
        }
    }

    public void alternarSom() {
        somLigado = audioDisponivel && !somLigado;
    }

    public boolean isSomLigado() {
        return somLigado;
    }

    /** Libera de uma vez todas as texturas e sons carregados. */
    public void dispose() {
        texturas.clear();
        sons.clear();
        gerenciador.dispose();
    }
}
