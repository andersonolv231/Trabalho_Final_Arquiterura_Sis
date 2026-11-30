# Missão Marte Unifor — Projeto Integrador (Grupo 01)

Projeto final da disciplina **Projeto e Arquitetura de Sistemas (UNIFOR, T200)**: evoluir o jogo de console *Missão Marte Unifor* até um jogo gráfico multiplataforma (desktop e Android) com servidor de ranking.

**Equipe:** Anderson Silverio de Oliveira · Igor Damasceno Andrade · Asafe

> Novo no repositório? Comece pelo [Guia da equipe](docs/GUIA-DA-EQUIPE.md). Ele explica de onde partimos, o que já está pronto, quem faz o quê e como usar a IA sem quebrar a parte dos outros.

## Onde está cada fase

| Fase | Pasta | Situação |
|---|---|---|
| 0 — Jogo original (console) | [`fases/fase-0-original`](fases/fase-0-original) | Preservada, sem alterações |
| 1 — Refatoração SOLID | [`fases/fase-01-refatoracao`](fases/fase-01-refatoracao) | Concluída (39 testes) |
| 2 — Gradle + JUnit 5 | [`fases/fase-02-gradle`](fases/fase-02-gradle) | Concluída (41 testes) |
| 3 e 4 — libGDX e interface gráfica | [`jogo/cliente`](jogo/cliente) (`dominio`, `core`, `lwjgl3`) | Jogável: sprites, sons, animações, telas de nova partida e ranking ([tutorial](docs/FASES-03-04-TUTORIAL.md)) |
| 5 — Servidor e ranking global | [`jogo/servidor`](jogo/servidor) + `jogo/cliente/core/.../rede` | Servidor completo ([API](docs/API.md), [publicação](jogo/servidor/DEPLOY.md)) e cliente integrado: login, envio de partidas, ranking global e histórico ([detalhes](docs/FASES-05-06-CLIENTE.md)) |
| 6 — Android | [`jogo/cliente/android`](jogo/cliente/android) | Controles por toque, endereço do servidor configurável e ranking local compatível; APK depende do Android SDK ([detalhes](docs/FASES-05-06-CLIENTE.md)) |
| 7 — Evolução livre | `jogo/cliente/dominio` (modo Expedição) | Implementada: células de combustível, com testes ([docs/FASE-07-MELHORIA.md](docs/FASE-07-MELHORIA.md)) |

As fases 0, 1 e 2 ficam congeladas. Daqui em diante, o desenvolvimento acontece em `jogo/`, e o fim de cada fase é marcado com uma tag do git (`fase-03`, `fase-04` etc.). O motivo dessa decisão está em [docs/ARQUITETURA.md](docs/ARQUITETURA.md).

## Requisitos

- **JDK 17 ou 21** (`java -version`). O Gradle 8.7 do projeto **não roda no Java 22 ou mais novo** (erro `Unsupported class file major version`); se o padrão da máquina for mais novo, aponte `JAVA_HOME` para um JDK 17 ou 21. O código é compilado para Java 17 (`options.release = 17`) em qualquer caso. Não precisa instalar o Gradle: cada projeto tem o seu Gradle Wrapper (`gradlew`).
- Placa de vídeo com OpenGL 2.0 ou superior, para rodar o cliente desktop.
- Android SDK (plataforma 34 e build-tools 34.0.0), só para gerar o APK. Informe o caminho em `jogo/cliente/local.properties` (`sdk.dir=...`) ou em `ANDROID_HOME`. Sem ele, o módulo `android` é ignorado e o desktop continua funcionando.
- Nenhum banco para instalar: o servidor usa H2 em arquivo.

## Como executar (Windows, PowerShell ou Git Bash)

Comandos rápidos abaixo. O passo a passo completo para **PC e celular** (Windows e Linux, controles, conexão com o servidor e problemas comuns) está em **[docs/TUTORIAL.md](docs/TUTORIAL.md)**.

```powershell
# Fase 0 — original
cd fases\fase-0-original
javac -encoding UTF-8 -d out src\exercicio10\*.java
java -cp out exercicio10.Main

# Fase 2 — console com Gradle
cd fases\fase-02-gradle
.\gradlew.bat test
.\gradlew.bat run --console=plain

# Cliente gráfico (desktop)
cd jogo\cliente
.\gradlew.bat test
.\gradlew.bat :lwjgl3:run

# Servidor (outro terminal) — http://localhost:8080/actuator/health
cd jogo\servidor
.\gradlew.bat test
.\gradlew.bat bootRun
```

No Git Bash, use `./gradlew` em vez de `.\gradlew.bat`. Na primeira execução, o wrapper baixa o Gradle 8.7 e as bibliotecas, então leva alguns minutos.

## Como jogar no celular (Android)

Resumo (o passo a passo completo, com Windows e Linux, está no **[tutorial](docs/TUTORIAL.md#4-app-no-celular-android)**):

1. Instale o Android SDK (Android Studio ou *command line tools*) e crie `jogo/cliente/local.properties` com `sdk.dir=...`.
2. Gere o APK: `cd jogo\cliente` e `.\gradlew.bat :android:assembleDebug` (sai em `android/build/outputs/apk/debug/android-debug.apk`).
3. Instale no celular: ligue a depuração USB e rode `adb install -r android/build/outputs/apk/debug/android-debug.apk`, ou envie o APK para o celular e abra o arquivo.
4. Para usar o servidor, suba-o com `SERVER_ADDRESS=0.0.0.0` e, no app, menu **Servidor**, informe `http://IP_DO_COMPUTADOR:8080`. Se a rede isolar os aparelhos, use o roteador do celular ou o cabo (`adb reverse tcp:8080 tcp:8080` e `http://localhost:8080`).

Sem servidor, o app funciona no modo convidado, com ranking local.

## Documentação

| Documento | Conteúdo |
|---|---|
| [docs/TUTORIAL.md](docs/TUTORIAL.md) | **Como rodar e jogar no PC e no celular**, conectar ao servidor e resolver problemas comuns |
| [docs/TESTES.md](docs/TESTES.md) | Resultados dos testes automatizados e manuais, evidências do Android e limitações |
| [docs/GUIA-DA-EQUIPE.md](docs/GUIA-DA-EQUIPE.md) | Ponto de partida, divisão das partes, fluxo de trabalho no Git e Kanban |
| [docs/ARQUITETURA.md](docs/ARQUITETURA.md) | Camadas, módulos, decisões técnicas e comparação antes/depois |
| [docs/FASES-03-04-TUTORIAL.md](docs/FASES-03-04-TUTORIAL.md) | libGDX: módulos, ciclo de vida, telas, recursos e animações |
| [docs/FASES-05-06-CLIENTE.md](docs/FASES-05-06-CLIENTE.md) | Integração cliente-servidor, falhas tratadas e Android |
| [docs/FASE-07-MELHORIA.md](docs/FASE-07-MELHORIA.md) | Melhoria livre: modo Expedição |
| [docs/API.md](docs/API.md) | Endpoints do servidor, formato de erro e configuração |
| [jogo/servidor/DEPLOY.md](jogo/servidor/DEPLOY.md) | Publicação do servidor: variáveis de ambiente, saúde e persistência |
| [docs/kanban/](docs/kanban/) | Backlog de issues pronto para importar no GitHub Project |
| [CLAUDE.md](CLAUDE.md) | Regras do projeto para quem usa IA (Claude, Copilot etc.) |
| [docs/RETROSPECTIVA.md](docs/RETROSPECTIVA.md) | Modelo da retrospectiva da Sprint 5 |
