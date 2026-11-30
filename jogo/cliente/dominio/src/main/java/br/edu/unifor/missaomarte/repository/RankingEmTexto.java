package br.edu.unifor.missaomarte.repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Ranking em JSON guardado em qualquer {@link ArmazemDeTexto}.
 *
 * <p>Criado para o Android, onde {@code java.nio.file.Files.readString} (usado
 * pelo {@link JsonRankingRepository}) só existe a partir do Android 13. O
 * formato JSON é o mesmo ({@link RankingJson}); só muda onde o texto fica.</p>
 */
public class RankingEmTexto implements RankingRepository {
    private final ArmazemDeTexto armazem;

    public RankingEmTexto(ArmazemDeTexto armazem) {
        this.armazem = armazem;
    }

    @Override
    public void salvar(RankingEntry entrada) {
        List<RankingEntry> entradas = listar();
        entradas.add(entrada);
        armazem.gravar(RankingJson.serializar(entradas));
    }

    /** Texto ausente ou corrompido vira ranking vazio, como no arquivo JSON. */
    @Override
    public List<RankingEntry> listar() {
        String texto = armazem.ler();
        if (texto == null || texto.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(RankingJson.desserializar(texto));
        } catch (IllegalArgumentException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public void limpar() {
        armazem.apagar();
    }
}
