package br.edu.unifor.missaomarte.grafico;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Animação de deslocamento: em vez de "pular" de uma célula para outra, cada
 * entidade desliza da posição desenhada até a posição real do domínio.
 *
 * <p>O domínio continua por turnos e não sabe nada de animação. Esta classe só
 * guarda onde cada entidade está <i>desenhada</i> (em células) e não usa libGDX.</p>
 */
public class PosicoesAnimadas {
    /** Velocidade do deslizamento, em células por segundo. */
    public static final float VELOCIDADE = 10f;

    private final Map<Object, float[]> desenhadas = new IdentityHashMap<>();

    /**
     * Aproxima a posição desenhada da posição real e devolve a posição a desenhar.
     * Na primeira vez que vê a entidade, ela aparece direto no lugar.
     */
    public float[] atualizar(Object entidade, int xReal, int yReal, float delta) {
        float[] posicao = desenhadas.get(entidade);
        if (posicao == null) {
            posicao = new float[] {xReal, yReal};
            desenhadas.put(entidade, posicao);
            return posicao;
        }
        float passo = VELOCIDADE * delta;
        posicao[0] = aproximar(posicao[0], xReal, passo);
        posicao[1] = aproximar(posicao[1], yReal, passo);
        return posicao;
    }

    /** Esquece entidades que saíram do mapa (passageiro embarcado, célula coletada). */
    public void manterSomente(Set<Object> presentes) {
        desenhadas.keySet().retainAll(presentes);
    }

    static float aproximar(float atual, float alvo, float passo) {
        if (Math.abs(alvo - atual) <= passo) {
            return alvo;
        }
        return atual + Math.signum(alvo - atual) * passo;
    }
}
