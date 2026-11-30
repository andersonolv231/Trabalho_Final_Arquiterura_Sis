package br.edu.unifor.missaomarte.servidor.autenticacao;

import br.edu.unifor.missaomarte.servidor.autenticacao.dto.LoginRequest;
import br.edu.unifor.missaomarte.servidor.autenticacao.dto.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autenticacao")
public class AutenticacaoController {

    private final AutenticacaoService servico;

    public AutenticacaoController(AutenticacaoService servico) {
        this.servico = servico;
    }

    @PostMapping("/login")
    public TokenResponse entrar(@Valid @RequestBody LoginRequest requisicao) {
        return servico.entrar(requisicao);
    }

    /** Rota protegida pelo interceptor: o token já foi validado quando chega aqui. */
    @PostMapping("/sair")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(HttpServletRequest requisicao) {
        servico.sair(AutenticacaoInterceptor.extrairToken(requisicao.getHeader(HttpHeaders.AUTHORIZATION)));
    }
}
