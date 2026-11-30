# Fases 3 e 4 — libGDX e interface gráfica

## Módulos e plataforma

| Módulo | Papel | Depende de |
|---|---|---|
| `dominio` | regras do jogo (as mesmas classes do console) | nada |
| `core` | telas, HUD, entrada, imagens e sons | `dominio` + libGDX |
| `lwjgl3` | abre a janela no Windows/Linux/macOS (`Lwjgl3Launcher`) | `core` |
| `android` | abre o jogo no celular (`AndroidLauncher`) | `core` |

O código das telas é o mesmo no desktop e no Android. Cada launcher só cria a configuração da plataforma e entrega um `MissaoMarteJogo` para a libGDX.

## Ciclo de vida

```text
create()  ->  resize()  ->  render() a cada quadro  ->  pause()/resume()  ->  dispose()
```

| Método | O que o Missão Marte faz |
|---|---|
| `create()` (`MissaoMarteJogo`) | cria `SpriteBatch`, `ShapeRenderer`, `BitmapFont` e `Recursos` (imagens e sons pelo `AssetManager`), monta o `JogoService` e abre a `TelaMenu` |
| `show()` / `hide()` (telas) | a `TelaNovaPartida` liga e desliga o `InputProcessor` da digitação |
| `resize()` (`TelaBase`) | atualiza o `ExtendViewport` e reposiciona os botões |
| `render(delta)` (`TelaBase`) | 1) atalho M (som); 2) toque/clique em botões; 3) `atualizar` (teclado e lógica do quadro); 4) `desenhar` |
| `dispose()` | cada tela é liberada ao trocar de tela (`trocarTela`); no fim, o jogo libera batch, formas, fonte e todos os recursos do `AssetManager` |

Regra seguida: **quem cria, libera**. As telas nunca criam `Texture` ou `Sound`; usam os de `Recursos`, que são liberados uma única vez.

## Telas

| Tela | Conteúdo |
|---|---|
| `TelaMenu` | Jogar, Ranking local, Limpar ranking (com confirmação), Sair. Número no teclado ou toque. |
| `TelaNovaPartida` | nome do piloto (digitado ou pela caixa de texto do sistema no celular), dificuldade, tamanho do mapa e modo (Clássico ou Expedição) |
| `TelaPartida` | mapa com sprites, legenda, HUD, mensagens e sons por evento, animações |
| `TelaRanking` | Top 5 local |

## Regras fora das telas

- `MapeamentoTeclas`: tecla vira `Comando`.
- `MensagensTurno` e `SonsDoTurno`: `EventoTurno` vira texto e som.
- `FormularioNovaPartida`: caracteres aceitos no nome e limites do mapa. Não importa libGDX.
- `PosicoesAnimadas`: posição desenhada de cada entidade (deslizamento entre células). Não importa libGDX.

A tela só chama `partida.executar(comando)` e desenha o resultado. Pontuação, colisão, vitória e ranking continuam em `Partida` e `JogoService`.

## Animações e áudio

- As entidades deslizam entre as células (10 células por segundo); passageiros e células de combustível pulsam; a tela pisca em vermelho na colisão.
- Sons de embarque, combustível, colisão, vitória e derrota. `M` liga e desliga; `-Dmissaomarte.semaudio=true` desliga o áudio desde o início.
- Recursos gerados pela equipe com `ferramentas/gerar_assets.py` (licença própria).

## Testes do core (sem janela)

`FormularioNovaPartidaTest`, `EventosDaTelaTest` (sons e mensagens a partir de partidas reais) e `PosicoesAnimadasTest`. Rodam com `gradlew test` sem abrir janela e sem OpenGL.
