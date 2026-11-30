# Fase 7 — Melhoria livre: modo Expedição (células de combustível)

## O que é

Um segundo modo de jogo, escolhido no menu. No modo **Expedição**, o mapa ganha células de combustível (`F`). Quando a nave passa por cima de uma célula, ela é coletada automaticamente e devolve **+6 pontos de combustível**. Isso cria uma decisão nova: vale a pena desviar do caminho até o passageiro para buscar combustível?

| Dificuldade | Células no mapa |
|---|---|
| Fácil | 1 |
| Médio | 2 |
| Difícil | 3 |

O modo **Clássico** continua sendo o padrão e é exatamente o jogo das fases anteriores.

## Como foi feito (pontos de extensão usados)

| Mudança | Onde | Por que não quebra o que já existia |
|---|---|---|
| Nova entidade `CelulaCombustivel` (símbolo `F`) | `dominio/model` | OCP: é só mais uma `EntidadeMapa`. A tela desenha pela cor do símbolo, sem `instanceof`. |
| Enum `ModoJogo` (`CLASSICO`, `EXPEDICAO`) | `dominio/model` | Cada modo informa quantas células quer por dificuldade. |
| `Missao.adicionarCelula` e `coletarCelulaNaPosicaoDaNave` | `dominio/model` | A camada de células fica logo antes da plataforma na prioridade de desenho, então nada que já era desenhado muda. |
| `GeradorMissao.gerar(dificuldade, mapa, modo)` | `dominio/service` | O método antigo `gerar(dificuldade, mapa)` chama o novo com `CLASSICO`. As células são colocadas **depois** de todas as outras entidades, usando as próximas posições da mesma lista embaralhada: com a mesma semente, passageiros, asteroides e inimigos ficam nas mesmas posições nos dois modos. |
| `Partida` coleta a célula depois de cada movimento | `dominio/service` | Sem células no mapa (modo clássico), o método não faz nada. Novo evento `COMBUSTIVEL_COLETADO`. |
| `JogoService.iniciarPartida(..., modo)` e `Partida.getModo()` | `dominio/service` | As assinaturas antigas continuam existindo e usam `CLASSICO`. O modo fica guardado na partida para a tela e o envio ao servidor. |
| Cor laranja, legenda e mensagem do evento | `core/grafico` | As telas só desenham; nenhuma regra nova nelas. |

Nenhuma regra antiga foi alterada: pontuação inicial, custo de 1 ponto por movimento, embarque, colisão, vitória e ranking são os mesmos.

## Testes

`ExpedicaoTest` (10 testes, rodam pelo `TodosOsTestesTest` sem abrir janela):

- o modo clássico não gera células (comportamento anterior preservado);
- com a mesma semente, o modo Expedição mantém passageiros, asteroides e inimigos nas mesmas posições do clássico (20 sementes);
- quantidade de células por dificuldade;
- mapa sem espaço livre não lança exceção (coloca só as células que cabem);
- passar pela célula soma a carga, remove a célula e não coleta duas vezes;
- a célula evita uma derrota por falta de combustível que aconteceria sem ela;
- a célula ocupa a posição e aparece com o símbolo `F`;
- embarcar parado em cima da célula não a coleta (só movimento coleta);
- carga inválida é recusada;
- `JogoService` usa o modo escolhido, a partida guarda o modo e o padrão continua clássico.

Os 34 testes de domínio que já existiam continuam passando sem alteração (44 no total).

## Limitação

O servidor não diferencia o modo de jogo no ranking global: uma vitória no modo Expedição pode ter pontuação maior que a mesma vitória no clássico. Se houver tempo, o campo `modo` pode ser enviado em `POST /api/partidas` e usado como filtro no ranking.
