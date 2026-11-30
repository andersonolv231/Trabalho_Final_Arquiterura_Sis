package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.autenticacao.JogadorAutenticado;
import br.edu.unifor.missaomarte.servidor.partida.dto.PartidaResponse;
import br.edu.unifor.missaomarte.servidor.partida.dto.RegistrarPartidaRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rotas protegidas: o {@code AutenticacaoInterceptor} já validou o token e preencheu o jogador. */
@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService servico;

    public PartidaController(PartidaService servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartidaResponse registrar(@RequestAttribute(JogadorAutenticado.ATRIBUTO) JogadorAutenticado jogador,
                                     @Valid @RequestBody RegistrarPartidaRequest requisicao) {
        return servico.registrar(jogador, requisicao);
    }

    @GetMapping("/minhas")
    public List<PartidaResponse> minhas(@RequestAttribute(JogadorAutenticado.ATRIBUTO) JogadorAutenticado jogador,
                                        @RequestParam(defaultValue = "10") int limite) {
        return servico.historico(jogador, limite);
    }
}
