package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.grafico.FormularioEntrada.Campo;
import br.edu.unifor.missaomarte.grafico.FormularioEntrada.Modo;
import br.edu.unifor.missaomarte.rede.Resposta;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

/**
 * Entrar ou criar conta.
 *
 * <p>Teclado: TAB troca de campo, F2 alterna entre entrar e criar conta, ENTER
 * confirma, ESC volta. No celular, tocar no campo abre o teclado do sistema
 * (a senha usa o teclado de senha). Enquanto a resposta não chega, a tela
 * mostra "Conectando..." e ignora novos envios.</p>
 */
public class TelaEntrada extends TelaBase {
    private final FormularioEntrada formulario = new FormularioEntrada();
    private String mensagem = "";
    private boolean enviando;
    private final InputAdapter digitacao = new InputAdapter() {
        @Override
        public boolean keyTyped(char caractere) {
            if (enviando) {
                return false;
            }
            if (caractere == '\b') {
                formulario.apagar();
                return true;
            }
            return formulario.digitar(caractere);
        }
    };

    public TelaEntrada(MissaoMarteJogo jogo) {
        super(jogo);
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
        return false; // a letra M faz parte do texto
    }

    @Override
    protected void reposicionarBotoes() {
        botoes.clear();
        float x = largura() / 2f - 300f;
        adicionarBotao(x, altura() - 210f, 600f, 50f, "Usuário", () -> editar(Campo.USUARIO));
        adicionarBotao(x, altura() - 280f, 600f, 50f, "Senha", () -> editar(Campo.SENHA));
        adicionarBotao(x, altura() - 360f, 600f, 46f, "Alternar: entrar / criar conta (F2)", this::alternarModo);
        adicionarBotao(x, 50f, 280f, 56f, "Voltar", this::voltar);
        adicionarBotao(x + 320f, 50f, 280f, 56f, "Confirmar", this::confirmar);
    }

    private void alternarModo() {
        formulario.alternarModo();
        mensagem = "";
    }

    /** Seleciona o campo; no celular, abre a caixa de texto do sistema. */
    private void editar(Campo campo) {
        formulario.selecionar(campo);
        if (!jogo.isModoToque()) {
            return;
        }
        Input.OnscreenKeyboardType tipo = campo == Campo.SENHA
                ? Input.OnscreenKeyboardType.Password : Input.OnscreenKeyboardType.Default;
        Gdx.input.getTextInput(new Input.TextInputListener() {
            @Override
            public void input(String texto) {
                Gdx.app.postRunnable(() -> formulario.definir(campo, texto));
            }

            @Override
            public void canceled() {
            }
        }, campo == Campo.SENHA ? "Senha" : "Usuário", campo == Campo.SENHA ? "" : formulario.getUsuario(),
                "", tipo);
    }

    private void voltar() {
        if (!enviando) {
            jogo.trocarTela(new TelaMenu(jogo));
        }
    }

    private void confirmar() {
        if (enviando) {
            return;
        }
        String erro = formulario.validar();
        if (erro != null) {
            mensagem = erro;
            return;
        }
        enviando = true;
        mensagem = formulario.getModo() == Modo.ENTRAR ? "Conectando..." : "Criando a conta...";
        Resposta<Void> resposta = new Resposta<>() {
            @Override
            public void sucesso(Void valor) {
                enviando = false;
                if (jogo.getScreen() == TelaEntrada.this) {
                    jogo.trocarTela(new TelaMenu(jogo, "Bem-vindo, " + jogo.getClienteRanking().usuarioLogado() + "!"));
                }
            }

            @Override
            public void falha(String motivo) {
                enviando = false;
                mensagem = motivo;
            }
        };
        String usuario = formulario.getUsuario();
        String senha = formulario.getSenha();
        formulario.limparSenha();
        if (formulario.getModo() == Modo.ENTRAR) {
            jogo.getClienteRanking().entrar(usuario, senha, resposta);
        } else {
            jogo.getClienteRanking().cadastrar(usuario, senha, resposta);
        }
    }

    @Override
    protected boolean atualizar(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            voltar();
            return jogo.getScreen() != this;
        }
        if (enviando) {
            return false;
        }
        if (Gdx.input.isKeyJustPressed(Keys.TAB) || Gdx.input.isKeyJustPressed(Keys.UP)
                || Gdx.input.isKeyJustPressed(Keys.DOWN)) {
            formulario.trocarCampo();
        }
        if (Gdx.input.isKeyJustPressed(Keys.F2)) {
            alternarModo();
        }
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.NUMPAD_ENTER)) {
            confirmar();
        }
        return false;
    }

    @Override
    protected void desenhar(float delta) {
        botoes.get(0).setRotulo(rotuloCampo(Campo.USUARIO, "Usuário: " + formulario.getUsuario()));
        botoes.get(1).setRotulo(rotuloCampo(Campo.SENHA, "Senha: " + formulario.senhaMascarada()));
        botoes.get(4).setRotulo(formulario.getModo() == Modo.ENTRAR ? "Entrar" : "Criar conta");
        jogo.getBatch().begin();
        textoCentralizado(formulario.getModo() == Modo.ENTRAR ? "ENTRAR NA CONTA" : "CRIAR CONTA", altura() - 60f);
        textoCentralizado("Servidor: " + jogo.getClienteRanking().enderecoServidor(), altura() - 100f);
        if (formulario.getModo() == Modo.CRIAR_CONTA) {
            textoCentralizado("Usuário: 3 a 30 letras, números, ponto, hífen ou _.  Senha: 6 a 72 caracteres.",
                    altura() - 400f);
        }
        textoCentralizado(mensagem, 195f);
        textoCentralizado("TAB troca o campo   F2 entrar/criar   ENTER confirma   ESC volta", 155f);
        jogo.getBatch().end();
    }

    private String rotuloCampo(Campo campo, String texto) {
        boolean ativo = formulario.getCampo() == campo;
        boolean cursor = ativo && !enviando && (System.currentTimeMillis() / 500) % 2 == 0;
        return (ativo ? "> " : "") + texto + (cursor ? "_" : "");
    }
}
