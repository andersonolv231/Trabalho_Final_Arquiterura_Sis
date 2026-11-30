package br.edu.unifor.missaomarte.servidor.autenticacao;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenAcessoRepository extends JpaRepository<TokenAcesso, Long> {

    @Query("select t from TokenAcesso t join fetch t.jogador where t.tokenHash = :tokenHash")
    Optional<TokenAcesso> buscarComJogador(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("delete from TokenAcesso t where t.expiraEm <= :agora")
    int apagarExpirados(@Param("agora") Instant agora);

    @Modifying
    @Query("delete from TokenAcesso t where t.tokenHash = :tokenHash")
    int apagarPorHash(@Param("tokenHash") String tokenHash);
}
