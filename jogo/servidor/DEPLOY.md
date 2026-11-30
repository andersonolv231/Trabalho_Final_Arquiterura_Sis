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

## 6. Exemplo com container (opcional)

```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
ENV SERVER_ADDRESS=0.0.0.0 MISSAOMARTE_DADOS=/dados
VOLUME /dados
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

```bash
docker build -t missao-marte-servidor .
docker run -p 8080:8080 -v dados-missaomarte:/dados missao-marte-servidor
```

## Checklist antes de publicar

- [ ] `gradlew test` passando
- [ ] `/actuator/health` responde `UP`
- [ ] `MISSAOMARTE_DADOS` aponta para disco persistente (ou a limitação está documentada)
- [ ] Nenhuma senha, token ou chave em arquivo versionado
