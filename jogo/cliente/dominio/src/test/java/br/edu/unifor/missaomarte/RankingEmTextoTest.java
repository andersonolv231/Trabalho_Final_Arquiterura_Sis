package br.edu.unifor.missaomarte;

import java.util.List;
import java.util.Map;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.repository.ArmazemDeTexto;
import br.edu.unifor.missaomarte.repository.RankingEmTexto;
import br.edu.unifor.missaomarte.repository.RankingEntry;

/** Ranking guardado como texto (usado no Android, sobre as preferências da libGDX). */
final class RankingEmTextoTest {
    private RankingEmTextoTest() {
    }

    static void registrar(Map<String, Verifica.Acao> t) {
        t.put("RankingEmTexto: salva, lista e limpa", RankingEmTextoTest::salvaListaLimpa);
        t.put("RankingEmTexto: texto corrompido vira ranking vazio", RankingEmTextoTest::corrompido);
        t.put("RankingEmTexto: nome com aspas e barra não quebra o JSON", RankingEmTextoTest::caracteresEspeciais);
    }

    /** Armazém em memória: o mesmo papel das preferências do Android. */
    static final class ArmazemEmMemoria implements ArmazemDeTexto {
        String texto;

        @Override
        public String ler() {
            return texto;
        }

        @Override
        public void gravar(String novo) {
            texto = novo;
        }

        @Override
        public void apagar() {
            texto = null;
        }
    }

    private static RankingEntry entrada(String nome, int pontos) {
        return new RankingEntry(nome, pontos, Dificuldade.FACIL, 4, "2026-11-29 22:00:00", 60);
    }

    private static void salvaListaLimpa() {
        ArmazemEmMemoria armazem = new ArmazemEmMemoria();
        RankingEmTexto ranking = new RankingEmTexto(armazem);
        Verifica.igual(0, ranking.listar().size(), "vazio no começo");
        ranking.salvar(entrada("Igor", 40));
        ranking.salvar(entrada("Asafe", 30));
        List<RankingEntry> lidas = new RankingEmTexto(armazem).listar();
        Verifica.igual(2, lidas.size(), "duas entradas, lidas por outra instância");
        Verifica.igual("Igor", lidas.get(0).getNomePiloto(), "nome");
        Verifica.igual(40, lidas.get(0).getPontuacao(), "pontos");
        ranking.limpar();
        Verifica.igual(0, ranking.listar().size(), "vazio depois de limpar");
    }

    private static void corrompido() {
        ArmazemEmMemoria armazem = new ArmazemEmMemoria();
        armazem.texto = "[{\"nome\": ";
        Verifica.igual(0, new RankingEmTexto(armazem).listar().size(), "corrompido");
    }

    private static void caracteresEspeciais() {
        ArmazemEmMemoria armazem = new ArmazemEmMemoria();
        RankingEmTexto ranking = new RankingEmTexto(armazem);
        ranking.salvar(entrada("Ana \"A\" \\ B", 10));
        Verifica.igual("Ana \"A\" \\ B", ranking.listar().get(0).getNomePiloto(), "nome preservado");
    }
}
