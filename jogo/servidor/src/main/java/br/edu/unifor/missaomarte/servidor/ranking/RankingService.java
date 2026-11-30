package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.Partida;
import br.edu.unifor.missaomarte.servidor.partida.PartidaRepository;
import br.edu.unifor.missaomarte.servidor.partida.PartidaService;
import br.edu.unifor.missaomarte.servidor.partida.ResultadoPartida;
import br.edu.unifor.missaomarte.servidor.ranking.dto.ItemRankingResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ranking global: só vitórias, da maior pontuação para a menor; no empate, a mais antiga primeiro. */
@Service
public class RankingService {

    private final PartidaRepository partidas;

    public RankingService(PartidaRepository partidas) {
        this.partidas = partidas;
    }

    @Transactional(readOnly = true)
    public List<ItemRankingResponse> melhores(int limite) {
        List<Partida> melhores = partidas.melhores(ResultadoPartida.VITORIA,
                PageRequest.of(0, PartidaService.validarLimite(limite)));
        List<ItemRankingResponse> ranking = new ArrayList<>();
        for (int i = 0; i < melhores.size(); i++) {
            Partida p = melhores.get(i);
            ranking.add(new ItemRankingResponse(i + 1, p.getJogador().getUsuario(), p.getPontuacao(),
                    p.getDificuldade(), p.getModo(), p.getRegistradaEm()));
        }
        return ranking;
    }
}
