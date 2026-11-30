package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.rede.ConfiguracaoServidor;
import br.edu.unifor.missaomarte.rede.Resposta;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

/**
 * Endereço do servidor, configurável dentro do jogo (necessário no celular).
 *
 * <p>Só o endereço é salvo nas preferências do aparelho. Não há senha, token ou
 * chave no aplicativo. Ao salvar, o jogo testa o {@code /actuator/health}.</p>
 */
public class TelaServidor extends TelaBase {
    private final StringBuilder endereco = new StringBuilder();
    private String mensagem = "";
    private boolean testando;
    private final InputAdapter digitacao = new InputAdapter() {
        @Override
        public boolean keyTyped(char c) {
            if (c == '\b') {
                if (endereco.length() > 0) {
                    endereco.deleteCharAt(endereco.length() - 1);
                }
                return true;
            }
            if (c > ' ' && c < 0x7f && endereco.length() < 100) {
                endereco.append(c);
                return true;
            }
            return false;
        }
    };

    public TelaServidor(MissaoMarteJogo jogo) {
        super(jogo);
        endereco.append(jogo.getClienteRanking().enderecoServidor());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(digitacao);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    protected boolean atalhoDeSomAtivo() {
        return false;
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        float x = largura() / 2f - 320f;
        adicionarBotao(x, altura() - 230f, 640f, 50f, "", this::editar);
        adicionarBotao(x, altura() - 310f, 310f, 50f, "Salvar e testar", this::salvarETestar);
        adicionarBotao(x + 330f, altura() - 310f, 310f, 50f, "Restaurar padrão", this::restaurarPadrao);
        adicionarBotao((largura() - 280f) / 2f, 50f, 280f, 56f, "Voltar", this::voltar);
    }

    private void editar() {
        if (!jogo.isModoToque()) {
            return;
        }
        Gdx.input.getTextInput(new Input.TextInputListener() {
            @Override
            public void input(String texto) {
                Gdx.app.postRunnable(() -> {
                    endereco.setLength(0);
                    endereco.append(texto.trim());
                });
            }

            @Override
            public void canceled() {
            }
        }, "Endereço do servidor", endereco.toString(), "http://192.168.0.10:8080", Input.OnscreenKeyboardType.URI);
    }

    private void restaurarPadrao() {
        endereco.setLength(0);
        endereco.append(Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Android
                ? ConfiguracaoServidor.PADRAO_ANDROID : ConfiguracaoServidor.PADRAO);
        mensagem = "Endereço padrão. Use \"Salvar e testar\" para aplicar.";
    }

    private void salvarETestar() {
        if (testando) {
            return;
        }
        ConfiguracaoServidor nova;
        try {
            nova = new ConfiguracaoServidor(endereco.toString());
        } catch (IllegalArgumentException invalido) {
            mensagem = invalido.getMessage();
            return;
        }
        boolean estavaLogado = jogo.getClienteRanking().autenticado();
        jogo.getClienteRanking().alterarServidor(nova);
        jogo.getPreferencias().salvarEnderecoServidor(nova.getUrlBase());
        endereco.setLength(0);
        endereco.append(nova.getUrlBase());
        testando = true;
        mensagem = (estavaLogado ? "Sessão encerrada (servidor trocado). " : "") + "Testando conexão...";
        jogo.getClienteRanking().verificarServidor(new Resposta<>() {
            @Override
            public void sucesso(Void valor) {
                testando = false;
                mensagem = "Salvo. O servidor respondeu.";
            }

            @Override
            public void falha(String motivo) {
                testando = false;
                mensagem = "Salvo, mas: " + motivo;
            }
        });
    }

    private void voltar() {
        jogo.trocarTela(new TelaMenu(jogo));
    }

    @Override
    protected boolean atualizar(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            voltar();
            return true;
        }
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.NUMPAD_ENTER)) {
            salvarETestar();
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        boolean cursor = (System.currentTimeMillis() / 500) % 2 == 0;
        botoes.get(0).setRotulo(endereco + (cursor ? "_" : ""));
        jogo.getBatch().begin();
        textoCentralizado("ENDEREÇO DO SERVIDOR", altura() - 60f);
        textoCentralizado("Em uso: " + jogo.getClienteRanking().enderecoServidor(), altura() - 110f);
        textoCentralizado("Digite o endereço (ex.: http://192.168.0.10:8080) e pressione ENTER.", altura() - 150f);
        textoCentralizado(mensagem, altura() - 370f);
        textoCentralizado("No celular, use o IP do computador na mesma rede Wi-Fi (veja jogo/servidor/DEPLOY.md).",
                160f);
        jogo.getBatch().end();
    }
}
