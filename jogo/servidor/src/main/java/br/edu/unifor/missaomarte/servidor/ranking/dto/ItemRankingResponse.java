package br.edu.unifor.missaomarte.servidor.ranking.dto;

import br.edu.unifor.missaomarte.servidor.partida.Dificuldade;
import br.edu.unifor.missaomarte.servidor.partida.ModoJogo;
import java.time.Instant;

public record ItemRankingResponse(int posicao, String usuario, int pontuacao, Dificuldade dificuldade,
                                  ModoJogo modo, Instant data) {
}
