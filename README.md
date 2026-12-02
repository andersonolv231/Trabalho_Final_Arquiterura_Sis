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
| 5 — Servidor e ranking global | [`jogo/servidor`](jogo/servidor) + `jogo/cliente/core/.../rede` | Servidor completo e publicado no Render ([API](docs/API.md), [publicação](jogo/servidor/DEPLOY.md)) e cliente integrado: login, envio de partidas, ranking global e histórico ([detalhes](docs/FASES-05-06-CLIENTE.md)) |
| 6 — Android | [`jogo/cliente/android`](jogo/cliente/android) | Controles por toque, endereço do servidor configurável e ranking local compatível; APK depende do Android SDK ([detalhes](docs/FASES-05-06-CLIENTE.md)) |
| 7 — Evolução livre | `jogo/cliente/dominio` (modo Expedição) | Implementada: células de combustível, com testes ([docs/FASE-07-MELHORIA.md](docs/FASE-07-MELHORIA.md)) |

As fases 0, 1 e 2 ficam congeladas. Daqui em diante, o desenvolvimento acontece em `jogo/`, e o fim de cada fase é marcado com uma tag do git (`fase-03`, `fase-04` etc.). O motivo dessa decisão está em [docs/ARQUITETURA.md](docs/ARQUITETURA.md).

## Servidor publicado

O servidor está no ar no Render: **https://missao-marte-servidor-x7yv.onrender.com** (saúde em [`/actuator/health`](https://missao-marte-servidor-x7yv.onrender.com/actuator/health), ranking em [`/api/ranking`](https://missao-marte-servidor-x7yv.onrender.com/api/ranking)).

O plano grátis hiberna depois de 15 minutos sem acesso e leva até uns 3 minutos para acordar; o banco é apagado quando ele hiberna ou é publicado de novo. Antes de usar, acorde o servidor (`./executar.sh acordar` ou abra o `/actuator/health` no navegador). Detalhes em [jogo/servidor/DEPLOY.md](jogo/servidor/DEPLOY.md).

## Requisitos

| Item | Para quê | Observação |
|---|---|---|
| **JDK 17 ou 21** | tudo | O Gradle 8.7 do projeto **não roda no Java 22 ou mais novo** (erro `Unsupported class file major version`). Os scripts `executar.sh` e `executar.ps1` escolhem sozinhos um JDK 21 ou 17 instalado. |
| Git | baixar o projeto | |
| Placa de vídeo com OpenGL 2.0+ | jogo no PC | |
| Android SDK (API 34, build-tools 34.0.0) | só para gerar o APK | Sem ele, o módulo `android` é ignorado e o resto funciona. |

Não precisa instalar Gradle nem banco de dados: cada projeto tem o seu `gradlew`, e o servidor usa H2 em arquivo. Na primeira execução, o Gradle baixa as bibliotecas (alguns minutos, com internet).

| Sistema | Como instalar o JDK 21 e o Git |
|---|---|
| Fedora | `sudo dnf install java-21-openjdk-devel git` (ou o Temurin 21 do repositório Adoptium) |
| Ubuntu/Debian | `sudo apt install openjdk-21-jdk git` |
| Windows | `winget install EclipseAdoptium.Temurin.21.JDK` e `winget install Git.Git` (feche e abra o terminal depois) |

## Como executar no Linux

### Jeito rápido: script `executar.sh`

```bash
git clone https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis.git
cd Trabalho_Final_Arquiterura_Sis
chmod +x executar.sh

./executar.sh preparar      # na véspera: baixa dependências e roda os testes (41 + 96 + 19)
./executar.sh acordar       # acorda o servidor do Render
./executar.sh jogo          # abre o jogo conectado ao Render
```

| Comando | O que faz |
|---|---|
| `./executar.sh jogo` | jogo no PC, conectado ao Render |
| `./executar.sh jogo local` | jogo conectado ao servidor do próprio computador |
| `./executar.sh jogo-toque` | jogo com os botões de toque do celular (para mostrar no PC) |
| `./executar.sh console` | versão de console (Fase 2) |
| `./executar.sh servidor` | servidor neste computador, aceitando conexões da rede (mostra o IP para o celular) |
| `./executar.sh acordar` | acorda o Render e espera responder `UP` |
| `./executar.sh testes` | roda todos os testes e mostra o total |
| `./executar.sh apk` / `instalar-apk` | gera o APK / instala no celular conectado por cabo |

### Comandos manuais

Se a máquina tiver um Java mais novo como padrão, aponte para o 21 antes (o nome da pasta aparece em `ls /usr/lib/jvm`):

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk     # Fedora com Temurin: /usr/lib/jvm/temurin-21-jdk
export PATH="$JAVA_HOME/bin:$PATH"
```

```bash
# Jogo no PC (outro servidor: troque o endereço)
cd jogo/cliente
./gradlew :lwjgl3:run -Dmissaomarte.servidor=https://missao-marte-servidor-x7yv.onrender.com

# Servidor no próprio computador (outro terminal)
cd jogo/servidor
SERVER_ADDRESS=0.0.0.0 ./gradlew bootRun

# Testes
cd fases/fase-02-gradle && ./gradlew test
cd jogo/cliente && ./gradlew test
cd jogo/servidor && ./gradlew test

# Versões anteriores
cd fases/fase-02-gradle && ./gradlew run --console=plain      # console com Gradle
cd fases/fase-0-original && javac -encoding UTF-8 -d out src/exercicio10/*.java && java -cp out exercicio10.Main
```

## Como executar no Windows

### Jeito rápido: script `executar.ps1`

No PowerShell (normal, não precisa de administrador):

```powershell
git clone -c core.autocrlf=false https://github.com/andersonolv231/Trabalho_Final_Arquiterura_Sis.git
cd Trabalho_Final_Arquiterura_Sis

powershell -ExecutionPolicy Bypass -File .\executar.ps1 preparar
powershell -ExecutionPolicy Bypass -File .\executar.ps1 acordar
powershell -ExecutionPolicy Bypass -File .\executar.ps1 jogo
```

Os comandos são os mesmos do Linux (`jogo local`, `jogo-toque`, `console`, `servidor`, `testes`, `apk`, `instalar-apk`). Evite clonar dentro do OneDrive: a sincronização das pastas `.git` e `build` costuma travar o Gradle.

### Comandos manuais

```powershell
# Jogo no PC (as aspas evitam que o PowerShell quebre o -D no ponto)
cd jogo\cliente
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.servidor=https://missao-marte-servidor-x7yv.onrender.com"

# Servidor no próprio computador (outro terminal)
cd jogo\servidor
$env:SERVER_ADDRESS = "0.0.0.0"; .\gradlew.bat bootRun

# Testes
cd fases\fase-02-gradle; .\gradlew.bat test
cd jogo\cliente; .\gradlew.bat test
cd jogo\servidor; .\gradlew.bat test
```

Se aparecer `Unsupported class file major version`, defina o JDK 21 antes: `$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21..."` (complete com o nome da pasta).

## Como jogar

| Tela | PC | Celular |
|---|---|---|
| Menu | número da opção ou clique | toque |
| Nova partida | digite o nome; ←/→ dificuldade; ↑/↓ mapa; TAB modo; ENTER começa | **Editar**, `< >`, `- +`, **Alternar modo**, **Iniciar missão** |
| Partida | WASD ou setas movem; C ou espaço embarca; Q aborta; M som | direcional `^ v < >`, **Embarcar**, **Abortar** (pede confirmação) |
| Conta | **Entrar ou criar conta**; F2 alterna entre entrar e criar | toque em **Usuário**, **Senha** e **Alternar** |

Objetivo: pegar todos os passageiros (cada movimento gasta 1 ponto de combustível; asteroides e inimigos tiram vida) e voltar à plataforma `L`. No modo **Expedição**, as células laranja `F` devolvem 6 de combustível. Sem conta, o ranking é local; com conta, as partidas vão para o ranking global e o histórico.

## Como jogar no celular (Android)

1. **Gerar o APK** (precisa do Android SDK, veja o [tutorial, seção 4.1](docs/TUTORIAL.md#41-instalar-o-android-sdk-no-computador)): `./executar.sh apk` (Linux) ou `executar.ps1 apk` (Windows). O arquivo sai em `jogo/cliente/android/build/outputs/apk/debug/android-debug.apk`.
2. **Instalar:** com a depuração USB ligada e o cabo conectado, `./executar.sh instalar-apk`. Sem cabo, mande o APK para o celular e abra o arquivo.
3. **Conectar ao servidor:** no app, menu **Servidor**, digite `https://missao-marte-servidor-x7yv.onrender.com` e toque em **Salvar e testar**. Funciona em qualquer rede, inclusive nos dados móveis.

Para usar o servidor do próprio computador em vez do Render, veja o [tutorial, seção 4.4](docs/TUTORIAL.md#44-conectar-o-celular-ao-servidor) (mesma rede Wi-Fi, roteador do celular ou cabo com `adb reverse`). Sem servidor, o app funciona no modo convidado, com ranking local.

Passo a passo completo, com problemas comuns: **[docs/TUTORIAL.md](docs/TUTORIAL.md)**.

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
| [docs/apresentacao/](docs/apresentacao/) | Slides da apresentação final (PowerPoint e PDF) |
