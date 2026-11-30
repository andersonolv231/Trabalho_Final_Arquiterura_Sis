package br.edu.unifor.missaomarte.servidor.partida;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.ApiDeTeste;
import br.edu.unifor.missaomarte.servidor.autenticacao.TokenAcessoRepository;
import br.edu.unifor.missaomarte.servidor.jogador.JogadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:missaomarte-partidas;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PartidaControllerTest {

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
    void registraVitoriaEDerrota() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto1");
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.partida(48, "FACIL", 4, "VITORIA")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.pontuacao").value(48))
                .andExpect(jsonPath("$.modo").value("CLASSICO"))
                .andExpect(jsonPath("$.jogador").doesNotExist());
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.partida(0, "DIFICIL", 2, "DERROTA")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultado").value("DERROTA"));
    }

    @Test
    void aceitaModoExpedicao() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto2");
        String corpo = "{\"pontuacao\":60,\"dificuldade\":\"MEDIO\",\"modo\":\"EXPEDICAO\","
                + "\"passageirosResgatados\":5,\"duracaoSegundos\":90,\"resultado\":\"VITORIA\"}";
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modo").value("EXPEDICAO"));
    }

    @Test
    void dadosInvalidosDevolvem400NoFormatoPadrao() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto3");
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pontuacao\":-1,\"dificuldade\":\"FACIL\",\"passageirosResgatados\":9}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos.pontuacao").exists())
                .andExpect(jsonPath("$.campos.passageirosResgatados").exists())
                .andExpect(jsonPath("$.campos.duracaoSegundos").exists())
                .andExpect(jsonPath("$.campos.resultado").exists());
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.partida(10, "IMPOSSIVEL", 1, "VITORIA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("CORPO_INVALIDO"));
    }

    @Test
    void recusaResultadosImpossiveis() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto4");
        // Fácil: 30 iniciais + 4 passageiros x 20 = 110 no máximo.
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.partida(111, "FACIL", 4, "VITORIA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.pontuacao").exists());
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.partida(40, "MEDIO", 3, "VITORIA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.passageirosResgatados").exists());
    }

    @Test
    void historicoMostraSoAsPartidasDoJogadorDaMaisRecenteParaAMaisAntiga() throws Exception {
        String igor = ApiDeTeste.token(mockMvc, "igor");
        String asafe = ApiDeTeste.token(mockMvc, "asafe");
        registrar(igor, ApiDeTeste.partida(10, "FACIL", 1, "DERROTA"));
        registrar(asafe, ApiDeTeste.partida(50, "FACIL", 4, "VITORIA"));
        registrar(igor, ApiDeTeste.partida(60, "FACIL", 4, "VITORIA"));

        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas"), igor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].pontuacao").value(60))
                .andExpect(jsonPath("$[1].pontuacao").value(10));
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas?limite=1"), igor))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas?limite=0"), igor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.limite").exists());
    }

    private void registrar(String token, String corpo) throws Exception {
        mockMvc.perform(ApiDeTeste.comToken(post("/api/partidas"), token).contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());
    }
}
