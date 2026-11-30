package br.edu.unifor.missaomarte.servidor.autenticacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.ApiDeTeste;
import br.edu.unifor.missaomarte.servidor.jogador.Jogador;
import br.edu.unifor.missaomarte.servidor.jogador.JogadorRepository;
import br.edu.unifor.missaomarte.servidor.partida.PartidaRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:missaomarte-auth;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AutenticacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JogadorRepository jogadores;

    @Autowired
    private TokenAcessoRepository tokens;

    @Autowired
    private PartidaRepository partidas;

    @BeforeEach
    void limpar() {
        tokens.deleteAll();
        partidas.deleteAll();
        jogadores.deleteAll();
    }

    @Test
    void loginCorretoDevolveTokenEExpiracao() throws Exception {
        ApiDeTeste.cadastrar(mockMvc, "piloto1");
        mockMvc.perform(post("/api/autenticacao/login").contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.credenciais("PILOTO1", ApiDeTeste.SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiraEm").exists())
                .andExpect(jsonPath("$.usuario").value("piloto1"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void senhaErradaEUsuarioInexistenteTemAMesmaResposta() throws Exception {
        ApiDeTeste.cadastrar(mockMvc, "piloto2");
        mockMvc.perform(post("/api/autenticacao/login").contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.credenciais("piloto2", "errada123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("NAO_AUTORIZADO"))
                .andExpect(jsonPath("$.mensagem").value(AutenticacaoService.CREDENCIAIS_INVALIDAS));
        mockMvc.perform(post("/api/autenticacao/login").contentType(MediaType.APPLICATION_JSON)
                        .content(ApiDeTeste.credenciais("ninguem", "errada123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value(AutenticacaoService.CREDENCIAIS_INVALIDAS));
    }

    @Test
    void loginSemCamposDevolveErroDeValidacao() throws Exception {
        mockMvc.perform(post("/api/autenticacao/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos.usuario").exists())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void bancoGuardaSoOHashDoToken() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto3");
        assertThat(tokens.findAll()).hasSize(1);
        TokenAcesso salvo = tokens.findAll().get(0);
        assertThat(salvo.getTokenHash()).isNotEqualTo(token).isEqualTo(GeradorDeToken.hash(token));
    }

    @Test
    void rotaProtegidaRecusaTokenAusenteInvalidoOuExpirado() throws Exception {
        mockMvc.perform(get("/api/partidas/minhas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("NAO_AUTORIZADO"));
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas"), "token-inventado"))
                .andExpect(status().isUnauthorized());

        ApiDeTeste.cadastrar(mockMvc, "piloto4");
        Jogador jogador = jogadores.findByUsuarioIgnoreCase("piloto4").orElseThrow();
        tokens.save(new TokenAcesso(jogador, GeradorDeToken.hash("token-velho"), Instant.now().minusSeconds(60)));
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas"), "token-velho"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value(AutenticacaoService.TOKEN_INVALIDO));
    }

    @Test
    void sairInvalidaOToken() throws Exception {
        String token = ApiDeTeste.token(mockMvc, "piloto5");
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas"), token)).andExpect(status().isOk());
        mockMvc.perform(ApiDeTeste.comToken(post("/api/autenticacao/sair"), token)).andExpect(status().isNoContent());
        mockMvc.perform(ApiDeTeste.comToken(get("/api/partidas/minhas"), token)).andExpect(status().isUnauthorized());
    }
}
