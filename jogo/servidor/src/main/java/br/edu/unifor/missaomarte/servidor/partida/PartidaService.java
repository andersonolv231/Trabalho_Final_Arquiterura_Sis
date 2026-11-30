package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.autenticacao.JogadorAutenticado;
import br.edu.unifor.missaomarte.servidor.erro.DadosInvalidosException;
import br.edu.unifor.missaomarte.servidor.jogador.Jogador;
import br.edu.unifor.missaomarte.servidor.jogador.JogadorRepository;
import br.edu.unifor.missaomarte.servidor.partida.dto.PartidaResponse;
import br.edu.unifor.missaomarte.servidor.partida.dto.RegistrarPartidaRequest;
import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro e histórico de partidas.
 *
 * <p>Limitação: o servidor não executa o jogo, então não prova que o resultado
 * é verdadeiro. Ele só recusa o que é impossível pelas regras (vitória sem
 * todos os passageiros, pontuação acima do teto da dificuldade).</p>
 */
@Service
public class PartidaService {
    public static final int LIMITE_PADRAO = 10;
    public static final int LIMITE_MAXIMO = 50;

    private final PartidaRepository partidas;
    private final JogadorRepository jogadores;
    private final Clock relogio;

    public PartidaService(PartidaRepository partidas, JogadorRepository jogadores, Clock relogio) {
        this.partidas = partidas;
        this.jogadores = jogadores;
        this.relogio = relogio;
    }

    @Transactional
    public PartidaResponse registrar(JogadorAutenticado autenticado, RegistrarPartidaRequest requisicao) {
        validarPlausibilidade(requisicao);
        Jogador jogador = jogadores.getReferenceById(autenticado.id());
        Partida salva = partidas.save(new Partida(jogador, requisicao.pontuacao(), requisicao.dificuldade(),
                requisicao.modoOuPadrao(), requisicao.passageirosResgatados(), requisicao.duracaoSegundos(),
                requisicao.resultado(), relogio.instant()));
        return PartidaResponse.de(salva);
    }

    @Transactional(readOnly = true)
    public List<PartidaResponse> historico(JogadorAutenticado autenticado, int limite) {
        return partidas.historico(autenticado.id(), PageRequest.of(0, validarLimite(limite))).stream()
                .map(PartidaResponse::de)
                .toList();
    }

    public static int validarLimite(int limite) {
        if (limite < 1 || limite > LIMITE_MAXIMO) {
            throw new DadosInvalidosException("limite", "o limite deve estar entre 1 e " + LIMITE_MAXIMO);
        }
        return limite;
    }

    private static void validarPlausibilidade(RegistrarPartidaRequest r) {
        int maximo = r.dificuldade().pontuacaoMaxima(r.modoOuPadrao());
        if (r.pontuacao() > maximo) {
            throw new DadosInvalidosException("pontuacao",
                    "pontuação acima do máximo possível para a dificuldade (" + maximo + ")");
        }
        if (r.passageirosResgatados() > r.dificuldade().getPassageiros()) {
            throw new DadosInvalidosException("passageirosResgatados",
                    "a dificuldade tem só " + r.dificuldade().getPassageiros() + " passageiros");
        }
        if (r.resultado() == ResultadoPartida.VITORIA) {
            if (r.passageirosResgatados() != r.dificuldade().getPassageiros()) {
                throw new DadosInvalidosException("passageirosResgatados",
                        "uma vitória exige resgatar todos os passageiros");
            }
            if (r.pontuacao() < 1) {
                throw new DadosInvalidosException("pontuacao", "uma vitória termina com pontuação positiva");
            }
        }
    }
}
