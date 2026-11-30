package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Professor;
import br.edu.unifor.missaomarte.rede.ClienteRanking;
import br.edu.unifor.missaomarte.rede.ConfiguracaoServidor;
import br.edu.unifor.missaomarte.rede.ModoConvidado;
import br.edu.unifor.missaomarte.repository.JsonRankingRepository;
import br.edu.unifor.missaomarte.repository.RankingEmTexto;
import br.edu.unifor.missaomarte.repository.RankingRepository;
import br.edu.unifor.missaomarte.service.FabricaPassageiro;
import br.edu.unifor.missaomarte.service.GeradorMissao;
import br.edu.unifor.missaomarte.service.JogoService;
import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.List;
import java.util.Random;

/**
 * Raiz de composição do jogo gráfico (o equivalente ao {@code Main} da Fase 1).
 *
 * <p>Ciclo de vida: {@code create()} cria os recursos compartilhados (batch,
 * formas, fonte, imagens e sons) e o {@code JogoService}; cada tela usa esses
 * recursos sem criá-los; {@code dispose()} libera tudo. Ao trocar de tela, a
 * anterior é liberada em {@link #trocarTela}.</p>
 */
public class MissaoMarteJogo extends Game {
    public static final String ARQUIVO_RANKING = "ranking-missao-marte.json";

    private final ClienteRanking clienteRanking;
    private SpriteBatch batch;
    private ShapeRenderer formas;
    private BitmapFont fonte;
    private Recursos recursos;
    private PreferenciasDoJogo preferencias;
    private JogoService jogoService;

    public MissaoMarteJogo() {
        this(new ModoConvidado());
    }

    public MissaoMarteJogo(ClienteRanking clienteRanking) {
        this.clienteRanking = clienteRanking;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        formas = new ShapeRenderer();
        fonte = new BitmapFont();
        fonte.getData().setScale(1.4f);
        fonte.setUseIntegerPositions(false);
        recursos = new Recursos();
        preferencias = new PreferenciasDoJogo(Gdx.app.getPreferences("missao-marte-unifor"));
        aplicarServidorSalvo();

        Random random = criarRandom();
        jogoService = new JogoService(criarRanking(), new GeradorMissao(tiposPassageiro(), random), random);

        setScreen(new TelaMenu(this));
    }

    /**
     * Ranking local do modo convidado: no desktop, o mesmo arquivo JSON de antes;
     * no Android, as preferências do app ({@code Files.readString} não existe antes do Android 13).
     */
    protected RankingRepository criarRanking() {
        if (Gdx.app.getType() == ApplicationType.Android) {
            return new RankingEmTexto(preferencias.armazemDoRanking());
        }
        return new JsonRankingRepository(Gdx.files.local(ARQUIVO_RANKING).file().toPath());
    }

    /**
     * O endereço salvo na tela "Servidor" vale mais que o padrão do launcher,
     * mas não que um {@code -Dmissaomarte.servidor} passado explicitamente.
     */
    private void aplicarServidorSalvo() {
        String salvo = preferencias.enderecoServidor();
        if (salvo == null || System.getProperty(ConfiguracaoServidor.PROPRIEDADE) != null) {
            return;
        }
        try {
            clienteRanking.alterarServidor(new ConfiguracaoServidor(salvo));
        } catch (IllegalArgumentException invalido) {
            preferencias.esquecerEnderecoServidor();
        }
    }

    public void trocarTela(Screen novaTela) {
        Screen anterior = getScreen();
        setScreen(novaTela);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    @Override
    public void dispose() {
        Screen atual = getScreen();
        super.dispose();
        if (atual != null) {
            atual.dispose();
        }
        batch.dispose();
        formas.dispose();
        fonte.dispose();
        recursos.dispose();
    }

    /** Botões na tela durante a partida: sempre no Android, e no desktop com {@code -Dmissaomarte.toque=true}. */
    public boolean isModoToque() {
        return Gdx.app.getType() == ApplicationType.Android || Boolean.getBoolean("missaomarte.toque");
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public ShapeRenderer getFormas() {
        return formas;
    }

    public BitmapFont getFonte() {
        return fonte;
    }

    public PreferenciasDoJogo getPreferencias() {
        return preferencias;
    }

    public Recursos getRecursos() {
        return recursos;
    }

    public JogoService getJogoService() {
        return jogoService;
    }

    public ClienteRanking getClienteRanking() {
        return clienteRanking;
    }

    private static List<FabricaPassageiro> tiposPassageiro() {
        return List.of(
                (x, y) -> new Professor("Dr. Silva", x, y),
                (x, y) -> new Engenheiro("Eng. Rosa", x, y),
                (x, y) -> new Professor("Dr. Lima", x, y),
                (x, y) -> new Engenheiro("Eng. Carlos", x, y),
                (x, y) -> new Astronauta("Ast. Maria", x, y));
    }

    private static Random criarRandom() {
        String semente = System.getProperty("missaomarte.semente");
        if (semente != null) {
            try {
                return new Random(Long.parseLong(semente));
            } catch (NumberFormatException ignorada) {
                Gdx.app.log("MissaoMarte", "Semente inválida: " + semente);
            }
        }
        return new Random();
    }
}
