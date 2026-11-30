# API do servidor

Base: `http://localhost:8080`. Corpo sempre em JSON (`Content-Type: application/json`).

## Situação dos endpoints

| Método | Caminho | Autenticação | Situação |
|---|---|---|---|
| GET | `/actuator/health` | não | pronto |
| POST | `/api/jogadores` | não | pronto |
| POST | `/api/autenticacao/login` | não | pronto |
| POST | `/api/autenticacao/sair` | Bearer token | pronto |
| POST | `/api/partidas` | Bearer token | pronto |
| GET | `/api/partidas/minhas?limite=10` | Bearer token | pronto |
| GET | `/api/ranking?limite=10` | não | pronto |

Exemplos prontos para executar estão em [`jogo/servidor/requests.http`](../jogo/servidor/requests.http) (IntelliJ ou extensão REST Client do VS Code).

## Endpoints

### POST /api/jogadores
Requisição:
```json
{ "usuario": "piloto1", "senha": "segredo123" }
```
Regras: o usuário tem de 3 a 30 caracteres (letras, números, `.`, `-` e `_`); a senha tem de 6 a 72 caracteres (o BCrypt só considera os 72 primeiros bytes). O nome é único sem diferenciar maiúsculas de minúsculas.

Respostas:
- `201`: `{ "id": 1, "usuario": "piloto1", "criadoEm": "2026-11-25T16:00:00Z" }` (nunca devolve a senha nem o hash)
- `400`: erro de validação, com `campos` preenchido
- `409`: usuário já cadastrado

### POST /api/autenticacao/login
Requisição: `{ "usuario": "piloto1", "senha": "segredo123" }`

- `200`: `{ "token": "q3Zx...", "expiraEm": "2026-11-25T18:00:00Z", "usuario": "piloto1" }`
- `401`: `Usuário ou senha inválidos`, com a **mesma mensagem** para usuário inexistente e senha errada (não revela quais usuários existem)
- `400`: campos ausentes

Como funciona: o token é **opaco** (32 bytes de `SecureRandom` em Base64 URL). O banco guarda só o **hash SHA-256** do token (tabela `tokens`), nunca o valor. A validade vem de `MISSAOMARTE_TOKEN_VALIDADE_MINUTOS` (padrão 120). Tokens vencidos são apagados a cada novo login.

**Onde o token é validado:** em `AutenticacaoInterceptor` (um `HandlerInterceptor` registrado em `WebConfig` para `/api/partidas/**` e `/api/autenticacao/sair`). Ele lê `Authorization: Bearer <token>`, chama `AutenticacaoService.validar` e responde `401` se o token estiver ausente, for inválido ou estiver expirado. O controller recebe o jogador já autenticado; nunca lê o token.

### POST /api/autenticacao/sair
Cabeçalho: `Authorization: Bearer <token>`. Apaga o token do banco. Resposta `204`.

### POST /api/partidas
Cabeçalho: `Authorization: Bearer <token>`
```json
{ "pontuacao": 48, "dificuldade": "FACIL", "modo": "CLASSICO", "passageirosResgatados": 4, "duracaoSegundos": 95, "resultado": "VITORIA" }
```
Validações:
- `pontuacao >= 0`, `passageirosResgatados` entre 0 e 5, `duracaoSegundos >= 0` (campos obrigatórios: ausente vira `400`, não `0`);
- `dificuldade` em `FACIL|MEDIO|DIFICIL`, `resultado` em `VITORIA|DERROTA|ABORTADA` (valor fora da lista: `400 CORPO_INVALIDO`);
- `modo` é opcional: `CLASSICO` (padrão) ou `EXPEDICAO` (Fase 7);
- **resultados impossíveis** são recusados com `400 VALIDACAO`: pontuação acima do teto da dificuldade (pontos iniciais + todos os passageiros valendo 20 + as células do modo Expedição), mais passageiros do que a dificuldade tem, ou vitória sem resgatar todos.

Resposta `201`:
```json
{ "id": 7, "pontuacao": 48, "dificuldade": "FACIL", "modo": "CLASSICO", "passageirosResgatados": 4, "duracaoSegundos": 95, "resultado": "VITORIA", "data": "2026-11-25T16:10:00Z" }
```
O cliente envia **vitórias e derrotas** quando o jogador está logado; partidas abortadas não são enviadas.

### GET /api/partidas/minhas
Histórico do jogador autenticado, da partida mais recente para a mais antiga, no mesmo formato da resposta acima. Parâmetro `limite` de 1 a 50 (padrão 10). Só devolve partidas do dono do token.

### GET /api/ranking
Público. Parâmetro `limite` de 1 a 50 (padrão 10). Considera **só vitórias**, da maior pontuação para a menor; no empate, a partida mais antiga fica na frente. Um jogador pode aparecer mais de uma vez.
```json
[ { "posicao": 1, "usuario": "piloto1", "pontuacao": 48, "dificuldade": "FACIL", "modo": "CLASSICO", "data": "2026-11-25T16:10:00Z" } ]
```

## Formato padrão de erro

```json
{
  "momento": "2026-11-25T16:00:00Z",
  "status": 400,
  "erro": "VALIDACAO",
  "mensagem": "Dados inválidos",
  "campos": { "usuario": "o usuário deve ter entre 3 e 30 caracteres" }
}
```
Códigos de `erro`: `VALIDACAO` (inclusive parâmetros como `limite`), `CORPO_INVALIDO`, `CONFLITO`, `NAO_AUTORIZADO`, `ERRO_INTERNO` e `HTTP_<status>` para os erros do próprio Spring (404, 405 etc.). O `ERRO_INTERNO` nunca devolve detalhes da exceção.

## Configuração (variáveis de ambiente)

| Variável | Padrão | Uso |
|---|---|---|
| `PORT` | `8080` | porta HTTP |
| `SERVER_ADDRESS` | `localhost` | use `0.0.0.0` para aceitar conexões do celular na mesma rede |
| `MISSAOMARTE_DADOS` | `./dados` | pasta do banco H2 (em arquivo) |
| `MISSAOMARTE_TOKEN_VALIDADE_MINUTOS` | `120` | validade do token de login |

No cliente, o endereço do servidor vem de `-Dmissaomarte.servidor=http://IP:8080` (desktop) ou do menu **Servidor** do jogo (desktop e Android), que salva o endereço nas preferências do aparelho. Nenhum segredo fica no aplicativo.

## Limitação importante

O servidor **não executa a lógica do jogo**, então não tem como provar que a pontuação enviada pelo cliente é verdadeira. Um cliente modificado poderia enviar qualquer valor. O servidor faz o máximo que dá sem executar o jogo: recusa valores impossíveis (pontuação acima do teto da dificuldade, vitória sem todos os passageiros). Uma pontuação alta, mas possível, é aceita mesmo que seja falsa. Essa limitação deve constar no relatório. Para eliminar o problema, o servidor precisaria receber os comandos da partida e reexecutá-la com a mesma semente.

## Testando sem o jogo

```bash
curl -i -X POST http://localhost:8080/api/jogadores -H "Content-Type: application/json" -d "{\"usuario\":\"piloto1\",\"senha\":\"segredo123\"}"
curl -i -X POST http://localhost:8080/api/autenticacao/login -H "Content-Type: application/json" -d "{\"usuario\":\"piloto1\",\"senha\":\"segredo123\"}"
# copie o token da resposta
curl -i -X POST http://localhost:8080/api/partidas -H "Content-Type: application/json" -H "Authorization: Bearer COLE_O_TOKEN" -d "{\"pontuacao\":48,\"dificuldade\":\"FACIL\",\"passageirosResgatados\":4,\"duracaoSegundos\":95,\"resultado\":\"VITORIA\"}"
curl http://localhost:8080/api/ranking
curl http://localhost:8080/actuator/health
```
