package br.edu.unifor.missaomarte.servidor.ranking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.ApiDeTeste;
import br.edu.unifor.missaomarte.servidor.autenticacao.TokenAcessoRepository;
import br.edu.unifor.missaomarte.servidor.jogador.JogadorRepository;
import br.edu.unifor.missaomarte.servidor.partida.PartidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:missaomarte-ranking;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class RankingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PartidaRepository partidas;

    @Autowired
    private TokenAcessoRepository tokens;

    @Autowired
    private JogadorRepository jogadores;

    @BeforeEach
    void limpar() {
        partidas.deleteAll();
        tokens.deleteAll();
        jogadores.deleteAll();
    }

    @Test
    void rankingVazioEPublico() throws Exception {
        mockMvc.perform(get("/api/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void consideraSoVitoriasEmOrdemDecrescente() throws Exception {
        String anderson = ApiDeTeste.token(mockMvc, "anderson");
        String igor = ApiDeTeste.token(mockMvc, "igor");
        registrar(anderson, ApiDeTeste.partida(40, "FACIL", 4, "VITORIA"));
        registrar(igor, ApiDeTeste.partida(70, "FACIL", 4, "VITORIA"));
        registrar(igor, ApiDeTeste.partida(5, "FACIL", 2, "DERROTA"));

        mockMvc.perform(get("/api/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].usuario").value("igor"))
                .andExpect(jsonPath("$[0].pontuacao").value(70))
                .andExpect(jsonPath("$[1].usuario").value("anderson"))
                .andExpect(jsonPath("$[0].senhaHash").doesNotExist());
        mockMvc.perform(get("/api/ranking?limite=1")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void limiteForaDaFaixaOuNaoNumericoDevolve400() throws Exception {
        mockMvc.perform(get("/api/ranking?limite=51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.limite").exists());
        mockMvc.perform(get("/api/ranking?limite=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("VALIDACAO"));
    }

    private void registrar(String token, String corpo) throws Exception {
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());
    }
}
