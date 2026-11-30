# Cliente — jogo gráfico (libGDX)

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

Opções: `-Dmissaomarte.semente=5` (mapa reproduzível), `-Dmissaomarte.semaudio=true` (sem áudio).

Ciclo de vida, telas e recursos: [docs/FASES-03-04-TUTORIAL.md](../../docs/FASES-03-04-TUTORIAL.md).

Para gerar o APK, informe o SDK em `local.properties` (`sdk.dir=C\:\\Users\\<voce>\\AppData\\Local\\Android\\Sdk`) ou na variável `ANDROID_HOME`. O `local.properties` não vai para o Git.

O ranking local fica em `assets/ranking-missao-marte.json` no desktop, porque é a pasta de trabalho do `run`. Esse arquivo é ignorado pelo Git.
