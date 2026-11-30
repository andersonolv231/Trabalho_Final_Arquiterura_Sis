package br.edu.unifor.missaomarte.servidor.autenticacao;

import br.edu.unifor.missaomarte.servidor.autenticacao.dto.LoginRequest;
import br.edu.unifor.missaomarte.servidor.autenticacao.dto.TokenResponse;
import br.edu.unifor.missaomarte.servidor.erro.NaoAutorizadoException;
import br.edu.unifor.missaomarte.servidor.jogador.Jogador;
import br.edu.unifor.missaomarte.servidor.jogador.JogadorRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login, validação do token e saída da conta.
 *
 * <p>Usuário inexistente e senha errada devolvem a mesma mensagem, para não
 * revelar quais nomes de usuário existem.</p>
 */
@Service
public class AutenticacaoService {
    static final String CREDENCIAIS_INVALIDAS = "Usuário ou senha inválidos";
    static final String TOKEN_INVALIDO = "Sessão inválida ou expirada. Entre novamente.";

    private final JogadorRepository jogadores;
    private final TokenAcessoRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final GeradorDeToken geradorDeToken;
    private final Clock relogio;
    private final Duration validade;

    public AutenticacaoService(JogadorRepository jogadores, TokenAcessoRepository tokens,
                               PasswordEncoder passwordEncoder, GeradorDeToken geradorDeToken, Clock relogio,
                               @Value("${missaomarte.token.validade-minutos:120}") long validadeMinutos) {
        if (validadeMinutos < 1) {
            throw new IllegalArgumentException("missaomarte.token.validade-minutos deve ser positivo");
        }
        this.jogadores = jogadores;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.geradorDeToken = geradorDeToken;
        this.relogio = relogio;
        this.validade = Duration.ofMinutes(validadeMinutos);
    }

    @Transactional
    public TokenResponse entrar(LoginRequest requisicao) {
        Optional<Jogador> jogador = jogadores.findByUsuarioIgnoreCase(requisicao.usuario().trim());
        if (jogador.isEmpty() || !passwordEncoder.matches(requisicao.senha(), jogador.get().getSenhaHash())) {
            throw new NaoAutorizadoException(CREDENCIAIS_INVALIDAS);
        }
        Instant agora = relogio.instant();
        tokens.apagarExpirados(agora);
        String token = geradorDeToken.novoToken();
        Instant expiraEm = agora.plus(validade);
        tokens.save(new TokenAcesso(jogador.get(), GeradorDeToken.hash(token), expiraEm));
        return new TokenResponse(token, expiraEm, jogador.get().getUsuario());
    }

    /** @throws NaoAutorizadoException se o token não existir ou estiver expirado */
    @Transactional(readOnly = true)
    public JogadorAutenticado validar(String token) {
        if (token == null || token.isBlank()) {
            throw new NaoAutorizadoException(TOKEN_INVALIDO);
        }
        TokenAcesso salvo = tokens.buscarComJogador(GeradorDeToken.hash(token))
                .orElseThrow(() -> new NaoAutorizadoException(TOKEN_INVALIDO));
        if (salvo.expiradoEm(relogio.instant())) {
            throw new NaoAutorizadoException(TOKEN_INVALIDO);
        }
        return new JogadorAutenticado(salvo.getJogador().getId(), salvo.getJogador().getUsuario());
    }

    @Transactional
    public void sair(String token) {
        tokens.apagarPorHash(GeradorDeToken.hash(token));
    }
}
