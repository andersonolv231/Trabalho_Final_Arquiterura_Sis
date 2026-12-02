# Registro de testes

Execução de 29 e 30/11/2026, num notebook Fedora 44 com JDK 21 (Temurin 21.0.13), a partir de um clone limpo com as entregas da Sprint 4 aplicadas.

## Testes automatizados

| Projeto | Comando | Resultado |
|---|---|---|
| Fase 2 (console) | `cd fases/fase-02-gradle && ./gradlew test` | 41 testes passando |
| Cliente, módulo `dominio` | `cd jogo/cliente && ./gradlew test` | 49 testes passando (47 de regras + 2 de independência da libGDX) |
| Cliente, módulo `core` | (mesmo comando) | 47 testes passando (telas sem janela, JSON, cliente HTTP com servidor falso) |
| Servidor | `cd jogo/servidor && ./gradlew test` | 19 testes passando (MockMvc com H2 em memória) |
| Fase 1 | `javac` + `ExecutarTestes` | 39 testes passando |

## API (servidor rodando, com curl)

| Caso | Resultado |
|---|---|
| `GET /actuator/health` | `{"status":"UP"}` |
| Cadastro | `201`, resposta sem senha nem hash |
| Login | token emitido |
| Partida com token | `201`, com `modo` |
| Ranking e histórico | partida registrada aparece |
| Rota protegida sem token | `401` |
| Pontuação impossível (999 no Fácil) | `400 VALIDACAO`, teto de 110 |
| Log do servidor | não mostra senha nem token |

## Jogo desktop (manual)

Aprovado: menu com acentos, nova partida, sprites, sons, animações, ranking local com confirmação de limpeza, modo Expedição (células e +6), criar conta e entrar, envio de vitória e derrota, ranking global, histórico, servidor desligado sem travar o jogo, sair da conta, tela Servidor (endereço inválido e válido) e modo toque (`-Dmissaomarte.toque=true`).

Corrigido durante o teste: textos sobrepostos na tela Nova partida em tela cheia (viewport com 640 de altura).

## Android (manual, celular físico)

- `./gradlew :android:assembleDebug` gerou o APK de debug, instalado com `adb install`.
- Jogável só com toque; tela Servidor com "O servidor respondeu"; ranking global e histórico mostrando partidas do celular e do desktop, inclusive uma derrota no modo Expedição.
- Evidências: capturas de tela do celular (tela Servidor, ranking global e histórico).

## Publicação no Render (01/12/2026)

- Deploy do commit `9f60b0c` (merge do PR #2) concluído: build Docker com `BUILD SUCCESSFUL`, servidor iniciado na porta informada pelo Render (`Tomcat started on port 10000`) e status **Live**.
- Endereço: `https://missao-marte-servidor-x7yv.onrender.com`.
- Primeira inicialização: cerca de 2 minutos (`Started MissaoMarteServidorApplication in 115.796 seconds`).

## Limitações encontradas

- **Java 22 ou mais novo:** o Gradle 8.7 não roda (`Unsupported class file major version`). Use JDK 17 ou 21.
- **Wi-Fi doméstico:** o roteador de teste isola os aparelhos entre si (o `ping` do notebook para o celular falhou com "host de destino inalcançável"). A integração funcionou com o notebook conectado ao roteador do celular e também pelo cabo USB (`adb reverse tcp:8080 tcp:8080` e `http://localhost:8080` no app).
- **Render grátis:** hiberna depois de 15 minutos sem acesso (acordar leva até uns 3 minutos) e apaga o banco H2 ao hibernar, reiniciar ou publicar de novo.
- **Pontuação enviada pelo cliente:** o servidor recusa valores impossíveis, mas não executa o jogo para provar que uma pontuação possível é verdadeira (ver `docs/API.md`).
