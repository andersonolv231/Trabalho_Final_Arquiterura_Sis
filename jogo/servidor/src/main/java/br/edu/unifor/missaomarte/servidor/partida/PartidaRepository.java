package br.edu.unifor.missaomarte.servidor.partida;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    @Query("select p from Partida p where p.jogador.id = :jogadorId order by p.registradaEm desc, p.id desc")
    List<Partida> historico(@Param("jogadorId") Long jogadorId, Pageable pagina);

    @Query("select p from Partida p join fetch p.jogador where p.resultado = :resultado "
            + "order by p.pontuacao desc, p.registradaEm asc, p.id asc")
    List<Partida> melhores(@Param("resultado") ResultadoPartida resultado, Pageable pagina);
}
