package br.edu.unifor.missaomarte.servidor.autenticacao;

import br.edu.unifor.missaomarte.servidor.jogador.Jogador;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Token de acesso emitido no login.
 *
 * <p>O banco guarda só o hash SHA-256 do token, nunca o valor que o cliente
 * recebe. Quem ler o arquivo do H2 não consegue se passar por um jogador.</p>
 */
@Entity
@Table(name = "tokens")
public class TokenAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    protected TokenAcesso() {
    }

    public TokenAcesso(Jogador jogador, String tokenHash, Instant expiraEm) {
        this.jogador = jogador;
        this.tokenHash = tokenHash;
        this.expiraEm = expiraEm;
    }

    public boolean expiradoEm(Instant agora) {
        return !agora.isBefore(expiraEm);
    }

    public Long getId() {
        return id;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }
}
