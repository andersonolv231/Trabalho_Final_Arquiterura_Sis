# Publicação do servidor

O servidor é um JAR Spring Boot independente. A publicação real em nuvem não é obrigatória; este guia descreve o que é preciso para rodar fora do ambiente de desenvolvimento.

## 1. Gerar o JAR

```powershell
cd jogo\servidor
.\gradlew.bat test
.\gradlew.bat bootJar
```

O arquivo sai em `build/libs/missao-marte-servidor-1.0.0.jar`. Para rodar: `java -jar build/libs/<arquivo>.jar` com Java 17.

## 2. Variáveis de ambiente

| Variável | Padrão | Uso |
|---|---|---|
| `PORT` | `8080` | Porta HTTP. Serviços como Render e Railway definem essa variável sozinhos. |
| `SERVER_ADDRESS` | `localhost` | Endereço em que o servidor escuta. Use `0.0.0.0` para aceitar conexões de outros aparelhos (celular, outra máquina) ou dentro de um container. |
| `MISSAOMARTE_DADOS` | `./dados` | Pasta do banco H2 em arquivo. |
| `MISSAOMARTE_TOKEN_VALIDADE_MINUTOS` | `120` | Validade do token de login. |

Nenhuma variável é segredo: o token é opaco e guardado como hash, então não existe chave de assinatura para proteger. O usuário `sa` sem senha do H2 só vale para o arquivo local e o console web do H2 fica desligado (`spring.h2.console.enabled=false`).

## 3. Verificação de saúde

`GET /actuator/health` responde `200 {"status":"UP"}` quando o servidor e o banco estão no ar. Configure esse caminho como *health check* no serviço de hospedagem. Os detalhes internos ficam escondidos (`show-details=never`) e só o endpoint `health` é exposto.

## 4. Persistência dos dados

O H2 grava em `MISSAOMARTE_DADOS/missaomarte.mv.db`. Para não perder jogadores e partidas:

- aponte `MISSAOMARTE_DADOS` para um **volume persistente** (em container, por exemplo `-v dados-missaomarte:/dados` e `MISSAOMARTE_DADOS=/dados`);
- em hospedagens gratuitas sem disco persistente, o banco **é apagado a cada novo deploy ou reinício**; registre isso como limitação;
- faça cópia do arquivo `.mv.db` com o servidor parado;
- não rode dois servidores apontando para o mesmo arquivo (o H2 bloqueia o arquivo).

Para uso real, trocar o H2 por PostgreSQL seria só mudar `spring.datasource.*` e a dependência; o código não muda, porque o acesso é todo por JPA.

## 5. Celular na mesma rede Wi-Fi

```powershell
$env:SERVER_ADDRESS="0.0.0.0"; .\gradlew.bat bootRun
ipconfig   # anote o IPv4 da máquina, ex.: 192.168.0.15
```

No jogo (menu **Servidor**), informe `http://192.168.0.15:8080`. Se não conectar, libere a porta 8080 no Firewall do Windows para redes privadas. O aplicativo Android permite HTTP sem TLS (`usesCleartextTraffic`) só para essa demonstração em rede local; numa publicação real, use HTTPS.

## 6. Container (Docker)

O `Dockerfile` desta pasta compila o JAR a partir do código e roda só com o JRE 17. Ele já define `SERVER_ADDRESS=0.0.0.0` e guarda o banco em `/app/dados`.

```bash
cd jogo/servidor
docker build -t missao-marte-servidor .
docker run -p 8080:8080 -v dados-missaomarte:/app/dados missao-marte-servidor
```

Com o volume (`-v`), os dados sobrevivem quando o container é recriado.

## 7. Publicação no Render (plano grátis)

**Serviço da equipe:** `https://missao-marte-servidor-x7yv.onrender.com`, publicado da branch `main` em 01/12/2026 (deploy do merge do PR #2).

O Render não tem ambiente Java próprio, então o servidor é publicado como **Docker**, usando o `Dockerfile` acima.

1. Crie uma conta em https://render.com e clique em **New → Web Service**.
2. Escolha o repositório:
   - **Public Git Repository**: cole `https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis`. Não precisa de permissão no GitHub, mas cada novo deploy é manual;
   - ou conecte a conta do GitHub (o dono do repositório precisa autorizar o app do Render), e cada push na branch publica de novo sozinho.
3. Preencha:

| Campo | Valor |
|---|---|
| Name | `missao-marte-servidor` (vira `https://missao-marte-servidor.onrender.com`) |
| Branch | `main` |
| Root Directory | `jogo/servidor` |
| Language / Runtime | `Docker` |
| Instance Type | `Free` |
| Health Check Path (em *Advanced*) | `/actuator/health` |

Não precisa definir `PORT`: o Render informa a porta e o servidor a lê sozinho (`server.port=${PORT:8080}`). Não há variável secreta para cadastrar.

4. Clique em **Deploy Web Service**. O primeiro build leva alguns minutos (baixa o Gradle e as dependências). Quando o log mostrar `Started MissaoMarteServidorApplication` e o status ficar **Live**, teste `https://SEU-SERVICO.onrender.com/actuator/health`.
5. No jogo (PC ou celular), entre no menu **Servidor**, digite `https://SEU-SERVICO.onrender.com`, sem porta, e toque em **Salvar e testar**.

### Limitações do plano grátis

- **Hiberna depois de 15 minutos sem acesso.** A primeira requisição depois disso espera o servidor acordar; no nosso serviço, a inicialização levou cerca de 2 minutos (`Started ... in 115 seconds`), porque a máquina grátis é lenta. O jogo desiste depois de 6 segundos e mostra "Não foi possível conectar". Antes de demonstrar, rode `./executar.sh acordar` (ou abra o `/actuator/health` no navegador) e espere o `{"status":"UP"}`.
- **O banco é apagado** a cada novo deploy, reinício ou hibernação, porque o sistema de arquivos é efêmero e o plano grátis não aceita disco persistente. Contas e ranking somem: crie as contas de demonstração logo antes de apresentar. Para guardar dados de verdade, seria preciso um disco persistente (plano pago) ou trocar o H2 por um PostgreSQL. O código não muda, porque o acesso é todo por JPA.
- O Render serve o site por **HTTPS**, então a conexão do celular com o servidor publicado é criptografada.

## Checklist antes de publicar

- [ ] `gradlew test` passando
- [ ] `/actuator/health` responde `UP`
- [ ] `MISSAOMARTE_DADOS` aponta para disco persistente (ou a limitação está documentada, como no Render grátis)
- [ ] Nenhuma senha, token ou chave em arquivo versionado
