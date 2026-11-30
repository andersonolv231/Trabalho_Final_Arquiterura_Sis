package br.edu.unifor.missaomarte.servidor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Atalhos usados pelos testes de API: cadastrar, entrar e montar requisições autenticadas. */
public final class ApiDeTeste {
    public static final String SENHA = "segredo123";
    private static final ObjectMapper JSON = new ObjectMapper();

    private ApiDeTeste() {
    }

    public static void cadastrar(MockMvc mockMvc, String usuario) throws Exception {
        mockMvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(usuario, SENHA)))
                .andExpect(status().isCreated());
    }

    /** Cadastra (se preciso) e devolve um token válido. */
    public static String token(MockMvc mockMvc, String usuario) throws Exception {
        cadastrar(mockMvc, usuario);
        String corpo = mockMvc.perform(post("/api/autenticacao/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(usuario, SENHA)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = JSON.readTree(corpo);
        return json.get("token").asText();
    }

    public static MockHttpServletRequestBuilder comToken(MockHttpServletRequestBuilder requisicao, String token) {
        return requisicao.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    public static String credenciais(String usuario, String senha) {
        return "{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}";
    }

    public static String partida(int pontuacao, String dificuldade, int passageiros, String resultado) {
        return "{\"pontuacao\":" + pontuacao + ",\"dificuldade\":\"" + dificuldade + "\",\"passageirosResgatados\":"
                + passageiros + ",\"duracaoSegundos\":60,\"resultado\":\"" + resultado + "\"}";
    }
}
