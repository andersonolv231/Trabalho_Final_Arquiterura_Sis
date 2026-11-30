package br.edu.unifor.missaomarte.grafico;

import com.badlogic.gdx.math.Rectangle;

/** Área clicável/tocável da tela, com o texto e a ação. Usado em todos os menus e no modo toque. */
public class Botao {
    private final Rectangle area;
    private String rotulo;
    private final Runnable acao;

    public Botao(float x, float y, float largura, float altura, String rotulo, Runnable acao) {
        this.area = new Rectangle(x, y, largura, altura);
        this.rotulo = rotulo;
        this.acao = acao;
    }

    public boolean contem(float x, float y) {
        return area.contains(x, y);
    }

    public void acionar() {
        acao.run();
    }

    public Rectangle getArea() {
        return area;
    }

    public String getRotulo() {
        return rotulo;
    }

    public void setRotulo(String rotulo) {
        this.rotulo = rotulo;
    }
}
