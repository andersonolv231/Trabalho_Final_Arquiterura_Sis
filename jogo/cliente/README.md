# Cliente — jogo gráfico (libGDX)

Passo a passo para rodar no PC e instalar no celular: [docs/TUTORIAL.md](../../docs/TUTORIAL.md).

| Módulo | Conteúdo |
|---|---|
| `dominio` | regras do jogo, as mesmas da Fase 2 (sem libGDX) |
| `core` | `grafico` (telas, HUD, entrada) e `rede` (cliente do servidor) |
| `lwjgl3` | launcher desktop |
| `android` | launcher Android (incluído só quando há Android SDK) |

```powershell
.\gradlew.bat test
.\gradlew.bat :lwjgl3:run
.\gradlew.bat :lwjgl3:run -Dmissaomarte.semente=5
.\gradlew.bat :lwjgl3:run -Dmissaomarte.servidor=http://localhost:8080
.\gradlew.bat :android:assembleDebug
```

Controles: no menu, o número da opção ou um clique; na nova partida, digite o nome, setas mudam dificuldade e mapa, TAB alterna o modo (Clássico ou Expedição) e ENTER começa; na partida, WASD ou setas movem, C ou espaço embarca, Q aborta; M liga e desliga o som em qualquer tela (menos onde se digita).

Opções: `-Dmissaomarte.semente=5` (mapa reproduzível), `-Dmissaomarte.semaudio=true` (sem áudio), `-Dmissaomarte.toque=true` (controles por toque no desktop, para testar o modo celular com o mouse) e `-Dmissaomarte.servidor=http://IP:8080` (endereço do servidor; também configurável no menu **Servidor**).

Sem o servidor, o jogo funciona como convidado (ranking local). Com o servidor no ar, use **Entrar ou criar conta** no menu. Integração, falhas tratadas e Android: [docs/FASES-05-06-CLIENTE.md](../../docs/FASES-05-06-CLIENTE.md).

Ciclo de vida, telas e recursos: [docs/FASES-03-04-TUTORIAL.md](../../docs/FASES-03-04-TUTORIAL.md).

Para gerar o APK, informe o SDK em `local.properties` (`sdk.dir=C\:\\Users\\<voce>\\AppData\\Local\\Android\\Sdk`) ou na variável `ANDROID_HOME`. O `local.properties` não vai para o Git.

O ranking local fica em `assets/ranking-missao-marte.json` no desktop, porque é a pasta de trabalho do `run`. Esse arquivo é ignorado pelo Git.
