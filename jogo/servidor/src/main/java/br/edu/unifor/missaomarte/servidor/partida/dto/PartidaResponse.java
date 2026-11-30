package br.edu.unifor.missaomarte.servidor.partida.dto;

import br.edu.unifor.missaomarte.servidor.partida.Dificuldade;
import br.edu.unifor.missaomarte.servidor.partida.ModoJogo;
import br.edu.unifor.missaomarte.servidor.partida.Partida;
import br.edu.unifor.missaomarte.servidor.partida.ResultadoPartida;
import java.time.Instant;

public record PartidaResponse(Long id, int pontuacao, Dificuldade dificuldade, ModoJogo modo,
                              int passageirosResgatados, long duracaoSegundos, ResultadoPartida resultado,
                              Instant data) {

    public static PartidaResponse de(Partida partida) {
        return new PartidaResponse(partida.getId(), partida.getPontuacao(), partida.getDificuldade(),
                partida.getModo(), partida.getPassageirosResgatados(), partida.getDuracaoSegundos(),
                partida.getResultado(), partida.getRegistradaEm());
    }
}
