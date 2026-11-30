package br.edu.unifor.missaomarte.model;

/**
 * Célula de combustível deixada na superfície (melhoria da Fase 7).
 *
 * <p>Quando a nave passa por cima, a célula é coletada automaticamente e
 * devolve {@link #getCarga()} pontos de combustível. Não ocupa vaga na nave e
 * não conta para a vitória.</p>
 *
 * <p>OCP: é só mais uma {@link EntidadeMapa} com símbolo próprio. O desenho do
 * console e da tela gráfica já funciona pelo símbolo, sem {@code instanceof}.</p>
 */
public class CelulaCombustivel extends EntidadeMapa {
    public static final int CARGA_PADRAO = 6;

    private final int carga;

    public CelulaCombustivel(int x, int y) {
        this(x, y, CARGA_PADRAO);
    }

    public CelulaCombustivel(int x, int y, int carga) {
        super(x, y);
        if (carga < 1) {
            throw new IllegalArgumentException("A carga da célula deve ser positiva");
        }
        this.carga = carga;
    }

    public int getCarga() {
        return carga;
    }

    @Override
    public char getSimbolo() {
        return 'F';
    }
}
