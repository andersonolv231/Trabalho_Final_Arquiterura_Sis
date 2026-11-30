package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.ranking.dto.ItemRankingResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Público: qualquer um vê o ranking, inclusive o jogo em modo convidado. */
@RestController
@RequestMapping("/api/ranking")
public class RankingController {

    private final RankingService servico;

    public RankingController(RankingService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ItemRankingResponse> ranking(@RequestParam(defaultValue = "10") int limite) {
        return servico.melhores(limite);
    }
}
