package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.model.CelulaCombustivel;
import br.edu.unifor.missaomarte.model.EntidadeMapa;
import br.edu.unifor.missaomarte.model.Mapa;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.ModoJogo;
import br.edu.unifor.missaomarte.rede.PartidaConcluida;
import br.edu.unifor.missaomarte.rede.Resposta;
import br.edu.unifor.missaomarte.service.Comando;
import br.edu.unifor.missaomarte.service.EstadoPartida;
import br.edu.unifor.missaomarte.service.EventoTurno;
import br.edu.unifor.missaomarte.service.Partida;
import br.edu.unifor.missaomarte.service.ResultadoTurno;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tela da partida. Só traduz entrada em {@link Comando}, chama
 * {@code partida.executar} e desenha o resultado: nenhuma regra do jogo fica aqui.
 *
 * <p>Animações: as entidades deslizam entre as células ({@link PosicoesAnimadas}),
 * os passageiros pulsam e a tela pisca em vermelho na colisão. Sons e mensagens
 * vêm dos eventos do turno ({@link SonsDoTurno}, {@link MensagensTurno}).</p>
 */
public class TelaPartida extends TelaBase {
    protected static final float ALTURA_HUD = 110f;
    private static final float MARGEM = 20f;
    private static final float LARGURA_LEGENDA = 250f;
    private static final float DURACAO_PISCADA = 0.4f;
    private static final float LARGURA_CONTROLES = 240f;
    private static final String CONTROLES = "WASD/setas movem, C ou espaço embarca, Q aborta, M liga/desliga o som";
    private static final Map<Character, Color> CORES = Map.of(
            '@', Color.CYAN,
            'P', Color.PURPLE,
            'E', Color.LIME,
            'T', Color.GOLD,
            '#', Color.GRAY,
            'X', Color.RED,
            'L', Color.ROYAL,
            'F', Color.ORANGE);
    private static final Map<Character, String> LEGENDA = legenda();

    protected final Partida partida;
    private final PosicoesAnimadas animacao = new PosicoesAnimadas();
    protected String mensagem;
    private boolean resultadoRegistrado;
    private float piscada;
    private float tempo;
    private boolean enviando;
    private boolean envioFalhou;
    private String situacaoEnvio = "";
    private boolean confirmandoAbortar;

    public TelaPartida(MissaoMarteJogo jogo, Partida partida) {
        super(jogo);
        this.partida = partida;
        this.mensagem = controles();
    }

    @Override
    protected boolean atualizar(float delta) {
        tempo += delta;
        piscada = Math.max(0f, piscada - delta);
        if (!partida.emAndamento()) {
            if (envioFalhou && Gdx.input.isKeyJustPressed(Keys.R)) {
                enviarAoServidor();
            }
            if (!enviando && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.ESCAPE))) {
                return voltarAoMenu();
            }
            return false;
        }
        Comando comando = MapeamentoTeclas.comandoPressionado(Gdx.input);
        if (comando != null) {
            executar(comando);
        }
        return false;
    }

    private String controles() {
        return jogo.isModoToque() ? "Use o direcional e Embarcar. Leve todos à plataforma L." : CONTROLES;
    }

    /** Ponto único por onde passam teclado e botões de toque. */
    protected void executar(Comando comando) {
        if (!partida.emAndamento()) {
            return;
        }
        if (comando != Comando.ABORTAR) {
            confirmandoAbortar = false;
        }
        ResultadoTurno resultado = partida.executar(comando);
        String descricao = MensagensTurno.descrever(resultado);
        mensagem = descricao.isEmpty() ? controles() : descricao;
        for (Som som : SonsDoTurno.sons(resultado)) {
            jogo.getRecursos().tocar(som);
        }
        if (resultado.contem(EventoTurno.COLISAO) || resultado.contem(EventoTurno.NAVE_DESTRUIDA)) {
            piscada = DURACAO_PISCADA;
        }
        if (!partida.emAndamento()) {
            finalizar();
        }
    }

    /** @return {@code true} se a tela foi trocada (enquanto o resultado é enviado, não volta) */
    protected boolean voltarAoMenu() {
        if (enviando) {
            return false;
        }
        boolean sessaoPerdida = situacaoEnvio.contains("convidado");
        jogo.trocarTela(new TelaMenu(jogo, sessaoPerdida ? situacaoEnvio : ""));
        return true;
    }

    private void finalizar() {
        if (resultadoRegistrado) {
            return;
        }
        resultadoRegistrado = true;
        aoFinalizar();
        reposicionarBotoes();
    }

    /**
     * Fim da partida, como na versão-base: o convidado grava a vitória no ranking
     * local; quem está logado envia vitória e derrota ao servidor (a partida
     * abortada não é enviada).
     */
    protected void aoFinalizar() {
        if (!jogo.getClienteRanking().autenticado()) {
            if (jogo.getJogoService().registrarResultado(partida)) {
                mensagem += " Você entrou no Top 5 local!";
            }
            return;
        }
        if (partida.getEstado() != EstadoPartida.ABORTADA) {
            enviarAoServidor();
        }
    }

    /** Envio assíncrono: a tela continua desenhando enquanto espera; R tenta de novo se falhar. */
    private void enviarAoServidor() {
        if (enviando) {
            return;
        }
        if (!jogo.getClienteRanking().autenticado()) {
            envioFalhou = false;
            situacaoEnvio = "Sessão expirada: você voltou ao modo convidado.";
            return;
        }
        enviando = true;
        envioFalhou = false;
        situacaoEnvio = "Enviando o resultado ao servidor...";
        jogo.getClienteRanking().enviarPartida(PartidaConcluida.de(partida), new Resposta<>() {
            @Override
            public void sucesso(Void valor) {
                enviando = false;
                situacaoEnvio = "Resultado enviado ao ranking global.";
            }

            @Override
            public void falha(String motivo) {
                enviando = false;
                if (jogo.getClienteRanking().autenticado()) {
                    envioFalhou = true;
                    situacaoEnvio = "Não enviado: " + motivo + " (R tenta de novo)";
                } else {
                    situacaoEnvio = motivo + " Você voltou ao modo convidado.";
                }
            }
        });
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        if (!partida.emAndamento()) {
            adicionarBotao((largura() - 300f) / 2f, altura() - ALTURA_HUD - 70f, 300f, 54f,
                    "Voltar ao menu", this::voltarAoMenu);
            return;
        }
        if (jogo.isModoToque()) {
            adicionarControlesDeToque();
        }
    }

    /**
     * Controles por toque (Android, ou desktop com {@code -Dmissaomarte.toque=true}):
     * um direcional, Embarcar e Abortar, na faixa direita da tela, com botões
     * grandes o bastante para o dedo. Cada botão gera o mesmo {@link Comando} do teclado.
     */
    private void adicionarControlesDeToque() {
        float lado = 72f;
        float espaco = 6f;
        float centroX = largura() - LARGURA_CONTROLES / 2f;
        float baseY = MARGEM + 150f;
        adicionarBotao(centroX - lado / 2f, baseY + lado + espaco, lado, lado, "^", () -> executar(Comando.CIMA));
        adicionarBotao(centroX - lado / 2f, baseY - lado - espaco, lado, lado, "v", () -> executar(Comando.BAIXO));
        adicionarBotao(centroX - lado * 1.5f - espaco, baseY, lado, lado, "<", () -> executar(Comando.ESQUERDA));
        adicionarBotao(centroX + lado / 2f + espaco, baseY, lado, lado, ">", () -> executar(Comando.DIREITA));
        adicionarBotao(centroX - 100f, baseY + 2 * lado + 30f, 200f, 64f, "Embarcar", () -> executar(Comando.EMBARCAR));
        adicionarBotao(centroX - 100f, MARGEM, 200f, 50f, "Abortar", this::abortarPorToque);
    }

    /** Abortar pelo toque pede confirmação (um toque sem querer encerraria a partida). */
    private void abortarPorToque() {
        if (confirmandoAbortar) {
            executar(Comando.ABORTAR);
            return;
        }
        confirmandoAbortar = true;
        mensagem = "Toque em Abortar de novo para confirmar.";
    }

    // ------------------------------------------------------------------ desenho

    protected float larguraLivreParaOMapa() {
        float controles = jogo.isModoToque() && partida.emAndamento() ? LARGURA_CONTROLES : 0f;
        return largura() - LARGURA_LEGENDA - controles - 2 * MARGEM;
    }

    protected float alturaLivreParaOMapa() {
        return altura() - ALTURA_HUD - 2 * MARGEM;
    }

    private float tamanhoCelula(Mapa mapa) {
        int lado = mapa.getMaxX() - mapa.getMinX() + 1;
        return Math.max(4f, Math.min(larguraLivreParaOMapa(), alturaLivreParaOMapa()) / lado);
    }

    private float origemX(Mapa mapa, float celula) {
        int lado = mapa.getMaxX() - mapa.getMinX() + 1;
        return LARGURA_LEGENDA + MARGEM + (larguraLivreParaOMapa() - lado * celula) / 2f;
    }

    private float origemY(Mapa mapa, float celula) {
        int lado = mapa.getMaxY() - mapa.getMinY() + 1;
        return MARGEM + (alturaLivreParaOMapa() - lado * celula) / 2f;
    }

    private float telaX(Mapa mapa, float x, float celula) {
        return origemX(mapa, celula) + (x - mapa.getMinX()) * celula;
    }

    private float telaY(Mapa mapa, float y, float celula) {
        return origemY(mapa, celula) + (mapa.getMaxY() - y) * celula;
    }

    @Override
    protected void desenhar(float delta) {
        desenharMapa(delta);
        desenharLegenda();
        desenharHud();
        if (piscada > 0f) {
            desenharPiscada();
        }
    }

    private void desenharMapa(float delta) {
        Missao missao = partida.getMissao();
        Mapa mapa = missao.getMapa();
        float celula = tamanhoCelula(mapa);
        ShapeRenderer formas = jogo.getFormas();

        formas.begin(ShapeType.Filled);
        for (int y = mapa.getMinY(); y <= mapa.getMaxY(); y++) {
            for (int x = mapa.getMinX(); x <= mapa.getMaxX(); x++) {
                formas.setColor((x + y) % 2 == 0 ? 0.10f : 0.12f, 0.10f, 0.20f, 1f);
                formas.rect(telaX(mapa, x, celula) + 1, telaY(mapa, y, celula) + 1, celula - 2, celula - 2);
            }
        }
        formas.end();

        // Ordem de desenho: plataforma embaixo, nave por cima de tudo.
        List<EntidadeMapa> entidades = new ArrayList<>();
        entidades.add(missao.getPlataforma());
        entidades.addAll(missao.getCelulas());
        entidades.addAll(missao.getAsteroides());
        entidades.addAll(missao.getPassageiros());
        entidades.addAll(missao.getInimigos());
        entidades.add(missao.getNave());
        Set<Object> presentes = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        presentes.addAll(entidades);
        animacao.manterSomente(presentes);

        SpriteBatch batch = jogo.getBatch();
        List<EntidadeMapa> semImagem = new ArrayList<>();
        batch.begin();
        for (EntidadeMapa entidade : entidades) {
            float[] pos = animacao.atualizar(entidade, entidade.getX(), entidade.getY(), delta);
            Texture textura = jogo.getRecursos().textura(entidade.getSimbolo());
            if (textura == null) {
                semImagem.add(entidade);
                continue;
            }
            float escala = escala(entidade);
            float lado = celula * 0.9f * escala;
            float px = telaX(mapa, pos[0], celula) + (celula - lado) / 2f;
            float py = telaY(mapa, pos[1], celula) + (celula - lado) / 2f;
            batch.draw(textura, px, py, lado, lado);
        }
        batch.end();

        if (!semImagem.isEmpty()) {
            formas.begin(ShapeType.Filled);
            for (EntidadeMapa entidade : semImagem) {
                float[] pos = animacao.atualizar(entidade, entidade.getX(), entidade.getY(), 0f);
                formas.setColor(CORES.getOrDefault(entidade.getSimbolo(), Color.WHITE));
                formas.circle(telaX(mapa, pos[0], celula) + celula / 2f, telaY(mapa, pos[1], celula) + celula / 2f,
                        celula * 0.35f * escala(entidade));
            }
            formas.end();
        }
    }

    /** Passageiros e células pulsam para chamar a atenção. */
    private float escala(EntidadeMapa entidade) {
        char s = entidade.getSimbolo();
        boolean pulsa = s == 'P' || s == 'E' || s == 'T' || s == 'F';
        return pulsa ? 0.9f + 0.1f * (float) Math.sin(tempo * 5f) : 1f;
    }

    private void desenharLegenda() {
        float lado = 28f;
        float espaco = 36f;
        float topo = altura() - ALTURA_HUD - 50f;
        boolean mostrarCelula = partida.getModo() == ModoJogo.EXPEDICAO;
        List<Character> simbolos = new ArrayList<>();
        for (Character simbolo : LEGENDA.keySet()) {
            if (simbolo != 'F' || mostrarCelula) {
                simbolos.add(simbolo);
            }
        }

        ShapeRenderer formas = jogo.getFormas();
        formas.begin(ShapeType.Filled);
        for (int i = 0; i < simbolos.size(); i++) {
            if (jogo.getRecursos().textura(simbolos.get(i)) == null) {
                formas.setColor(CORES.getOrDefault(simbolos.get(i), Color.WHITE));
                formas.circle(MARGEM + lado / 2f, topo - i * espaco - lado / 2f, lado / 2f);
            }
        }
        formas.end();

        SpriteBatch batch = jogo.getBatch();
        batch.begin();
        texto("Legenda", MARGEM, topo + 30f);
        for (int i = 0; i < simbolos.size(); i++) {
            float y = topo - i * espaco - lado;
            Texture textura = jogo.getRecursos().textura(simbolos.get(i));
            if (textura != null) {
                batch.draw(textura, MARGEM, y, lado, lado);
            }
            texto(LEGENDA.get(simbolos.get(i)), MARGEM + lado + 10f, y + lado - 6f);
        }
        batch.end();
    }

    private static Map<Character, String> legenda() {
        Map<Character, String> itens = new LinkedHashMap<>();
        itens.put('@', "Nave (você)");
        itens.put('P', "Professor +10");
        itens.put('E', "Engenheiro +15");
        itens.put('T', "Astronauta +20");
        itens.put('#', "Asteroide");
        itens.put('X', "Inimigo");
        itens.put('L', "Plataforma");
        itens.put('F', "Combustível +" + CelulaCombustivel.CARGA_PADRAO);
        return itens;
    }

    private void desenharHud() {
        float topo = altura() - MARGEM;
        ShapeRenderer formas = jogo.getFormas();
        formas.begin(ShapeType.Filled);
        formas.setColor(0.06f, 0.07f, 0.15f, 1f);
        formas.rect(0, altura() - ALTURA_HUD, largura(), ALTURA_HUD);
        formas.end();

        jogo.getBatch().begin();
        String modo = partida.getModo() == ModoJogo.EXPEDICAO ? "  |  " + ModoJogo.EXPEDICAO : "";
        texto(String.format("Piloto: %s  |  %s  |  Pontos: %d  |  Vidas: %d  |  A bordo: %d/%d%s",
                partida.getPiloto(), partida.getDificuldade(), partida.getPontuacao(),
                partida.getMissao().getNave().getVidas(), partida.getPassageirosResgatados(),
                partida.getMissao().getNave().getCapacidade(), modo), MARGEM, topo);
        texto(mensagem, MARGEM, topo - 32f);
        if (!partida.emAndamento()) {
            String fim = "Resultado: " + descreverEstado(partida.getEstado());
            texto(situacaoEnvio.isEmpty() ? fim + "   (ENTER ou o botão para voltar)" : fim + "   " + situacaoEnvio,
                    MARGEM, topo - 64f);
        }
        jogo.getBatch().end();
    }

    private static String descreverEstado(EstadoPartida estado) {
        switch (estado) {
            case VITORIA:
                return "VITÓRIA";
            case DERROTA:
                return "DERROTA";
            case ABORTADA:
                return "ABORTADA";
            default:
                return "EM ANDAMENTO";
        }
    }

    private void desenharPiscada() {
        Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
        ShapeRenderer formas = jogo.getFormas();
        formas.begin(ShapeType.Filled);
        formas.setColor(1f, 0f, 0f, 0.35f * piscada / DURACAO_PISCADA);
        formas.rect(0, 0, largura(), altura());
        formas.end();
        Gdx.gl.glDisable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
    }
}
