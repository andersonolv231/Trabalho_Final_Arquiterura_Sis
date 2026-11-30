# Servidor — Spring Boot

API REST de cadastro, autenticação, partidas e ranking global. É um projeto independente: não depende do código do cliente. Os endpoints, o formato de erro e as variáveis de ambiente estão em [../../docs/API.md](../../docs/API.md).

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

Teste rápido: abra `http://localhost:8080/actuator/health` (deve responder `{"status":"UP"}`). Para testar todos os endpoints sem o jogo, use [`requests.http`](requests.http). Publicação, variáveis de ambiente e persistência: [`DEPLOY.md`](DEPLOY.md).

## Organização

| Pacote | Responsabilidade |
|---|---|
| `jogador` | cadastro (`POST /api/jogadores`) |
| `autenticacao` | login, token opaco guardado como hash, `AutenticacaoInterceptor` (valida o `Bearer` nas rotas protegidas) e saída da conta |
| `partida` | registro de partidas, validação de resultados impossíveis e histórico do jogador |
| `ranking` | ranking global público (só vitórias) |
| `erro` | `TratadorDeErros` e o formato `ErroResposta` |
| `config` | `PasswordEncoder` (BCrypt), `Clock` e o registro do interceptor |

Cada camada segue o mesmo caminho: `Controller` (HTTP e DTOs) → `Service` (regras) → `Repository` (JPA). Nenhuma entidade sai pela API.

## Testes

`gradlew test` roda os testes MockMvc com H2 em memória: cadastro, login (sucesso, senha errada, usuário inexistente), token ausente, inválido e expirado, saída da conta, registro de vitória e derrota, validação, resultados impossíveis, histórico só do dono e ranking (ordem, só vitórias e limite).

Para aceitar conexões do celular na mesma rede Wi-Fi:

```powershell
$env:SERVER_ADDRESS="0.0.0.0"; .\gradlew.bat bootRun
```

O banco H2 fica em `./dados` (ou na pasta definida em `MISSAOMARTE_DADOS`). Essa pasta é ignorada pelo Git.
