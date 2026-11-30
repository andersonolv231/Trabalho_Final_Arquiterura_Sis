package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoJogo;

/**
 * Estado da tela "Nova partida": nome do piloto, dificuldade, tamanho do mapa e modo.
 *
 * <p>Não importa libGDX: a tela só repassa teclas e toques para cá, e a lógica
 * (caracteres aceitos, limites do mapa) é testada sem abrir janela.</p>
 */
public final class FormularioNovaPartida {
    public static final int TAMANHO_MAXIMO_NOME = 20;
    public static final int TAMANHO_PADRAO_MAPA = 4;
    public static final int TAMANHO_MAXIMO_MAPA = 8;

    private final StringBuilder nome = new StringBuilder();
    private final boolean nomeFixo;
    private Dificuldade dificuldade = Dificuldade.MEDIO;
    private int tamanhoMapa = TAMANHO_PADRAO_MAPA;
    private ModoJogo modo = ModoJogo.CLASSICO;

    /** Convidado: o nome é digitado. */
    public FormularioNovaPartida() {
        this.nomeFixo = false;
    }

    /** Jogador logado: o nome é o da conta e não pode ser editado. */
    public FormularioNovaPartida(String nomeDaConta) {
        definirNome(nomeDaConta);
        this.nomeFixo = true;
    }

    public static boolean caractereAceito(char c) {
        return Character.isLetterOrDigit(c) || c == ' ' || c == '.' || c == '-' || c == '_';
    }

    /** @return {@code true} se o caractere entrou no nome */
    public boolean digitar(char c) {
        if (nomeFixo || !caractereAceito(c) || nome.length() >= TAMANHO_MAXIMO_NOME) {
            return false;
        }
        if (c == ' ' && (nome.length() == 0 || nome.charAt(nome.length() - 1) == ' ')) {
            return false;
        }
        nome.append(c);
        return true;
    }

    public void apagar() {
        if (!nomeFixo && nome.length() > 0) {
            nome.deleteCharAt(nome.length() - 1);
        }
    }

    /** Usado pela caixa de texto do Android: filtra o texto pelas mesmas regras da digitação. */
    public void definirNome(String texto) {
        if (nomeFixo) {
            return;
        }
        nome.setLength(0);
        if (texto != null) {
            for (char c : texto.trim().toCharArray()) {
                digitar(c);
            }
        }
    }

    public void proximaDificuldade() {
        Dificuldade[] todas = Dificuldade.values();
        dificuldade = todas[(dificuldade.ordinal() + 1) % todas.length];
        ajustarMapa();
    }

    public void dificuldadeAnterior() {
        Dificuldade[] todas = Dificuldade.values();
        dificuldade = todas[(dificuldade.ordinal() + todas.length - 1) % todas.length];
        ajustarMapa();
    }

    public void escolherDificuldade(Dificuldade escolhida) {
        dificuldade = escolhida;
        ajustarMapa();
    }

    public void aumentarMapa() {
        tamanhoMapa = Math.min(TAMANHO_MAXIMO_MAPA, tamanhoMapa + 1);
    }

    public void diminuirMapa() {
        tamanhoMapa = Math.max(tamanhoMinimoMapa(), tamanhoMapa - 1);
    }

    public void alternarModo() {
        modo = modo.alternar();
    }

    private void ajustarMapa() {
        tamanhoMapa = Math.max(tamanhoMinimoMapa(), tamanhoMapa);
    }

    public int tamanhoMinimoMapa() {
        return dificuldade.getTamanhoMinimoMapa();
    }

    /** Nome sem espaço sobrando no fim. Vazio vira o piloto padrão no {@code JogoService}. */
    public String getNome() {
        return nome.toString().trim();
    }

    public boolean isNomeFixo() {
        return nomeFixo;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getTamanhoMapa() {
        return tamanhoMapa;
    }

    public ModoJogo getModo() {
        return modo;
    }
}
