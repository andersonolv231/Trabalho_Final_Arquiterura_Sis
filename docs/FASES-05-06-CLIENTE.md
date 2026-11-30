# Fases 5 e 6 — Cliente integrado ao servidor e Android

## Como o cliente fala com o servidor

```text
Tela (TelaEntrada, TelaRanking, TelaPartida...)
   │  usa só a interface
   ▼
ClienteRanking  ◄── ClienteRankingHttp   (monta pedidos, guarda a sessão, interpreta respostas)
                        │  usa só a porta
                        ▼
                    TransporteHttp ◄── TransporteGdx   (Gdx.net + Gdx.app.postRunnable)
                                   ◄── ServidorFalso   (nos testes)
```

- **Port and Adapter / DIP:** as telas não conhecem HTTP; o `ClienteRankingHttp` não conhece a libGDX. Só o `TransporteGdx` usa `Gdx.net`.
- **Sem bloquear a interface:** `Gdx.net.sendHttpRequest` volta na hora. A resposta chega em outra thread, o corpo é lido ali e o resultado volta à thread de desenho com `Gdx.app.postRunnable`. Enquanto isso, a tela mostra "Carregando..." ou "Enviando...".
- **JSON:** `ConversorJson` monta e lê o contrato de `docs/API.md` com `JsonSimples`, que escapa aspas e barras (uma senha `a"b\c` não quebra o JSON).

## O que acontece quando algo dá errado

| Situação | Comportamento |
|---|---|
| Servidor desligado ou endereço errado | "Não foi possível conectar ao servidor em ..."; o jogo continua no modo convidado |
| Erro de validação, conflito, senha errada | mostra a mensagem do `ErroResposta` (primeiro campo ou `mensagem`) |
| Resposta que não é JSON (proxy, página HTML) | mensagem fixa por código HTTP; o corpo bruto nunca aparece |
| 401 em rota protegida (token expirado) | a sessão é descartada e o jogo volta ao modo convidado, com aviso |
| Envio da partida falhou | "Não enviado: motivo (R tenta de novo)"; ENTER é ignorado enquanto envia |

## Modos, como na versão-base

| | Convidado | Logado |
|---|---|---|
| Menu | Jogar, Ranking local, Limpar ranking local, Entrar ou criar conta, Servidor, Sair | Jogar, Ranking global, Meu histórico, Sair da conta, Servidor, Sair |
| Nova partida | digita o nome | usa o nome da conta |
| Fim da partida | grava a vitória no ranking local | envia vitória **e** derrota ao servidor (abortada não é enviada) |
| Ranking | local, síncrono | global, assíncrono (carregando, pronto, erro) |

A sessão (usuário e token) fica só na memória. Senha e token nunca são gravados, mostrados ou escritos em log (`Sessao`, `PedidoHttp` e `FormularioEntrada` escondem esses valores no `toString`).

## Android (Fase 6)

- **Reuso:** o módulo `android` tem só o `AndroidLauncher`; `core` e `dominio` são os mesmos do desktop.
- **Toque:** no Android (ou no desktop com `-Dmissaomarte.toque=true`), a partida mostra um direcional, Embarcar e Abortar (com confirmação). Todos os menus são botões tocáveis, e os campos de texto abrem o teclado do sistema (o de senha usa o teclado de senha).
- **Telas de vários tamanhos:** todas as telas usam `ExtendViewport` (mínimo 960 x 640 unidades) e o toque é convertido com `viewport.unproject`.
- **Endereço do servidor:** menu **Servidor**. É salvo nas preferências do aparelho e testado em `/actuator/health`. Padrão no Android: `http://10.0.2.2:8080` (o computador, visto do emulador). Num celular, use o IP do computador na mesma rede Wi-Fi e suba o servidor com `SERVER_ADDRESS=0.0.0.0` (veja `jogo/servidor/DEPLOY.md`). Nenhum segredo fica no app.
- **Ranking local no Android:** `RankingEmTexto` (no `dominio`) sobre as preferências do app, porque `Files.readString`, usado pelo `JsonRankingRepository` do desktop, só existe a partir do Android 13.

Para gerar o APK: informe o SDK em `jogo/cliente/local.properties` (`sdk.dir=...`) ou em `ANDROID_HOME` e rode `gradlew :android:assembleDebug`. O APK sai em `android/build/outputs/apk/debug/`. Se não houver SDK, registre a limitação e demonstre o modo toque no desktop com `-Dmissaomarte.toque=true`.

## Testes (sem janela, sem rede)

- `ClienteRankingHttpTest`: login, token nas rotas protegidas, cadastro com entrada automática, servidor desligado, resposta que não é JSON, 401 descartando a sessão, ranking público, sair e trocar de servidor (com um servidor falso).
- `ConversorJsonTest` e `JsonSimplesTest`: JSON de credenciais e partida (aspas, barras, negativos), sessão, ranking e histórico (inclusive vazios), mensagens de erro e data do histórico.
- `ConfiguracaoServidorTest` e `FormularioEntradaTest`: endereço do servidor, caracteres aceitos, limites, máscara da senha e validação de entrar e de criar conta.
- `RankingEmTextoTest` (no `dominio`): ranking guardado como texto.
