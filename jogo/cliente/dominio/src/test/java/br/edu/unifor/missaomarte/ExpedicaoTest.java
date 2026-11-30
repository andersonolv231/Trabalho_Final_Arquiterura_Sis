package br.edu.unifor.missaomarte;

import java.util.List;
import java.util.Map;
import java.util.Random;
import br.edu.unifor.missaomarte.model.CelulaCombustivel;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.EntidadeMapa;
import br.edu.unifor.missaomarte.model.Mapa;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.ModoJogo;
import br.edu.unifor.missaomarte.model.Professor;
import br.edu.unifor.missaomarte.repository.RankingEmMemoria;
import br.edu.unifor.missaomarte.service.Comando;
import br.edu.unifor.missaomarte.service.EstadoPartida;
import br.edu.unifor.missaomarte.service.EventoTurno;
import br.edu.unifor.missaomarte.service.GeradorMissao;
import br.edu.unifor.missaomarte.service.JogoService;
import br.edu.unifor.missaomarte.service.Partida;
import br.edu.unifor.missaomarte.service.ResultadoTurno;

/** Testes da melhoria da Fase 7: modo Expedição com células de combustível. */
final class ExpedicaoTest {
    private ExpedicaoTest() {
    }

    static void registrar(Map<String, Verifica.Acao> t) {
        t.put("Fase 7: modo clássico não gera células (comportamento anterior)", ExpedicaoTest::classicoSemCelulas);
        t.put("Fase 7: Expedição mantém as outras entidades nas mesmas posições", ExpedicaoTest::mesmasPosicoes);
        t.put("Fase 7: quantidade de células por dificuldade", ExpedicaoTest::quantidadePorDificuldade);
        t.put("Fase 7: mapa sem espaço coloca só as células que cabem", ExpedicaoTest::mapaSemEspaco);
        t.put("Fase 7: passar pela célula soma a carga e a remove do mapa", ExpedicaoTest::coletaSomaCarga);
        t.put("Fase 7: célula evita a derrota por falta de combustível", ExpedicaoTest::celulaSalvaDaDerrota);
        t.put("Fase 7: célula ocupa a posição e aparece com o símbolo F", ExpedicaoTest::celulaOcupaPosicao);
        t.put("Fase 7: embarcar em cima da célula não a coleta", ExpedicaoTest::embarcarNaoColeta);
        t.put("Fase 7: carga inválida é recusada", ExpedicaoTest::cargaInvalida);
        t.put("Fase 7: JogoService inicia partida no modo escolhido", ExpedicaoTest::servicoUsaModo);
    }

    private static GeradorMissao gerador(long semente) {
        return new GeradorMissao(Cenarios.TIPOS_PADRAO, new Random(semente));
    }

    private static void classicoSemCelulas() {
        for (Dificuldade d : Dificuldade.values()) {
            Missao missao = gerador(7).gerar(d, new Mapa(5));
            Verifica.igual(0, missao.getCelulas().size(), "células no modo clássico (" + d + ")");
            Verifica.igual(0, ModoJogo.CLASSICO.quantidadeCelulas(d), "quantidade no clássico");
        }
    }

    private static void mesmasPosicoes() {
        for (long semente = 1; semente <= 20; semente++) {
            Missao classica = gerador(semente).gerar(Dificuldade.DIFICIL, new Mapa(4), ModoJogo.CLASSICO);
            Missao expedicao = gerador(semente).gerar(Dificuldade.DIFICIL, new Mapa(4), ModoJogo.EXPEDICAO);
            Verifica.igual(posicoes(classica.getPassageiros()), posicoes(expedicao.getPassageiros()), "passageiros");
            Verifica.igual(posicoes(classica.getAsteroides()), posicoes(expedicao.getAsteroides()), "asteroides");
            Verifica.igual(posicoes(classica.getInimigos()), posicoes(expedicao.getInimigos()), "inimigos");
        }
    }

    private static void quantidadePorDificuldade() {
        Verifica.igual(1, gerador(3).gerar(Dificuldade.FACIL, new Mapa(4), ModoJogo.EXPEDICAO).getCelulas().size(), "fácil");
        Verifica.igual(2, gerador(3).gerar(Dificuldade.MEDIO, new Mapa(4), ModoJogo.EXPEDICAO).getCelulas().size(), "médio");
        Verifica.igual(3, gerador(3).gerar(Dificuldade.DIFICIL, new Mapa(4), ModoJogo.EXPEDICAO).getCelulas().size(), "difícil");
    }

    private static void mapaSemEspaco() {
        // No menor mapa aceito pelo Difícil pode não sobrar espaço para as 3 células:
        // o gerador coloca só as que couberem, sem lançar exceção.
        int minimo = Dificuldade.DIFICIL.getTamanhoMinimoMapa();
        Missao missao = gerador(1).gerar(Dificuldade.DIFICIL, new Mapa(minimo), ModoJogo.EXPEDICAO);
        int livres = new Mapa(minimo).getQuantidadeCelulas() - 1 - Dificuldade.DIFICIL.getTotalEntidades();
        Verifica.igual(Math.min(3, livres), missao.getCelulas().size(), "células que cabem");
    }

    private static void coletaSomaCarga() {
        Missao missao = Cenarios.missaoVazia(2);
        missao.adicionarPassageiro(new Professor("P", 2, 2));
        missao.adicionarCelula(new CelulaCombustivel(1, 0));
        Partida partida = Cenarios.partida(Dificuldade.FACIL, missao);

        ResultadoTurno r = partida.executar(Comando.DIREITA);

        Verifica.verdadeiro(r.contem(EventoTurno.COMBUSTIVEL_COLETADO), "evento de coleta");
        Verifica.igual(30 - 1 + CelulaCombustivel.CARGA_PADRAO, partida.getPontuacao(), "30 - 1 + carga");
        Verifica.igual(0, missao.getCelulas().size(), "célula removida");
        Verifica.igual(1, partida.getCelulasColetadas(), "contador");

        ResultadoTurno volta = partida.executar(Comando.ESQUERDA);
        partida.executar(Comando.DIREITA);
        Verifica.falso(volta.contem(EventoTurno.COMBUSTIVEL_COLETADO), "não coleta duas vezes");
        Verifica.igual(1, partida.getCelulasColetadas(), "contador continua 1");
    }

    private static void celulaSalvaDaDerrota() {
        // Sem a célula, 15 movimentos no Difícil zeram o combustível.
        Missao semCelula = Cenarios.missaoVazia(3);
        semCelula.adicionarPassageiro(new Professor("P", -3, -3));
        Partida derrota = Cenarios.partida(Dificuldade.DIFICIL, semCelula);
        andarEmVaiVem(derrota, 15);
        Verifica.igual(EstadoPartida.DERROTA, derrota.getEstado(), "sem célula perde");

        Missao comCelula = Cenarios.missaoVazia(3);
        comCelula.adicionarPassageiro(new Professor("P", -3, -3));
        comCelula.adicionarCelula(new CelulaCombustivel(1, 0));
        Partida salva = Cenarios.partida(Dificuldade.DIFICIL, comCelula);
        andarEmVaiVem(salva, 15);
        Verifica.igual(EstadoPartida.EM_ANDAMENTO, salva.getEstado(), "com célula continua");
        Verifica.igual(15 - 15 + CelulaCombustivel.CARGA_PADRAO, salva.getPontuacao(), "sobra a carga");
    }

    /** Vai e volta entre (0,0) e (1,0); nenhuma entidade perigosa no caminho. */
    private static void andarEmVaiVem(Partida partida, int movimentos) {
        for (int i = 0; i < movimentos && partida.emAndamento(); i++) {
            partida.executar(i % 2 == 0 ? Comando.DIREITA : Comando.ESQUERDA);
        }
    }

    private static void celulaOcupaPosicao() {
        Missao missao = Cenarios.missaoVazia(2);
        missao.adicionarCelula(new CelulaCombustivel(1, 1));
        Verifica.falso(missao.posicaoLivre(1, 1), "posição ocupada");
        Verifica.igual('F', missao.entidadeEm(1, 1).map(EntidadeMapa::getSimbolo).orElse(' '), "símbolo");
        Verifica.lanca(IllegalArgumentException.class,
                () -> missao.adicionarCelula(new CelulaCombustivel(1, 1)), "sobreposição");
    }

    private static void embarcarNaoColeta() {
        Missao missao = Cenarios.missaoVazia(2);
        missao.adicionarPassageiro(new Professor("P", 2, 2));
        Partida partida = Cenarios.partida(Dificuldade.FACIL, missao);
        // A célula aparece sob a nave sem movimento: só um movimento a coleta.
        missao.adicionarCelula(new CelulaCombustivel(1, 0));
        partida.executar(Comando.DIREITA);
        int pontos = partida.getPontuacao();
        ResultadoTurno r = partida.executar(Comando.EMBARCAR);
        Verifica.falso(r.contem(EventoTurno.COMBUSTIVEL_COLETADO), "embarque não coleta");
        Verifica.igual(pontos, partida.getPontuacao(), "pontos iguais");
    }

    private static void cargaInvalida() {
        Verifica.lanca(IllegalArgumentException.class, () -> new CelulaCombustivel(0, 0, 0), "carga zero");
    }

    private static void servicoUsaModo() {
        JogoService servico = new JogoService(new RankingEmMemoria(), gerador(5), new Random(5), Cenarios.RELOGIO_FIXO);
        Partida classica = servico.iniciarPartida("Igor", Dificuldade.MEDIO, 4);
        Partida expedicao = servico.iniciarPartida("Igor", Dificuldade.MEDIO, 4, ModoJogo.EXPEDICAO);
        Verifica.igual(0, classica.getMissao().getCelulas().size(), "padrão é clássico");
        Verifica.igual(2, expedicao.getMissao().getCelulas().size(), "expedição no médio");
        Verifica.igual(ModoJogo.CLASSICO, classica.getModo(), "partida guarda o modo clássico");
        Verifica.igual(ModoJogo.EXPEDICAO, expedicao.getModo(), "partida guarda o modo expedição");
    }

    private static List<String> posicoes(List<? extends EntidadeMapa> entidades) {
        return entidades.stream().map(e -> e.getSimbolo() + "(" + e.getX() + "," + e.getY() + ")").toList();
    }
}
