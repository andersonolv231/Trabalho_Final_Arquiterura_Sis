package br.edu.unifor.missaomarte.servidor.autenticacao;

import br.edu.unifor.missaomarte.servidor.erro.NaoAutorizadoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Exige {@code Authorization: Bearer <token>} nas rotas protegidas (registradas
 * em {@code WebConfig}). É aqui que o token é validado.
 *
 * <p>Se o token faltar, for inválido ou estiver expirado, lança
 * {@link NaoAutorizadoException}, que o {@code TratadorDeErros} converte em 401
 * no formato padrão. O token nunca é escrito em log.</p>
 */
@Component
public class AutenticacaoInterceptor implements HandlerInterceptor {
    private static final String PREFIXO = "Bearer ";

    private final AutenticacaoService autenticacao;

    public AutenticacaoInterceptor(AutenticacaoService autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(requisicao.getMethod())) {
            return true;
        }
        String token = extrairToken(requisicao.getHeader(HttpHeaders.AUTHORIZATION));
        requisicao.setAttribute(JogadorAutenticado.ATRIBUTO, autenticacao.validar(token));
        return true;
    }

    static String extrairToken(String cabecalho) {
        if (cabecalho == null || !cabecalho.regionMatches(true, 0, PREFIXO, 0, PREFIXO.length())) {
            throw new NaoAutorizadoException("Envie o cabeçalho Authorization: Bearer <token>");
        }
        return cabecalho.substring(PREFIXO.length()).trim();
    }
}
