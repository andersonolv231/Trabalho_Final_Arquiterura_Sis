package br.edu.unifor.missaomarte.repository;

/**
 * Lugar onde um texto pode ser guardado: um arquivo, as preferências do Android, a memória...
 *
 * <p>DIP: {@link RankingEmTexto} depende só desta interface. Quem conhece a
 * plataforma (libGDX, Android) fica fora do domínio e implementa este contrato.</p>
 */
public interface ArmazemDeTexto {
    /** @return o texto guardado ou {@code null} se ainda não houver nada */
    String ler();

    void gravar(String texto);

    void apagar();
}
