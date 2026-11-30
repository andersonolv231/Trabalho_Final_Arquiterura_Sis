package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.jogador.Jogador;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** Resultado de uma partida enviado pelo cliente. Nunca sai pela API: veja os DTOs em {@code partida.dto}. */
@Entity
@Table(name = "partidas", indexes = {
        @Index(name = "idx_partidas_ranking", columnList = "resultado, pontuacao"),
        @Index(name = "idx_partidas_jogador", columnList = "jogador_id, registrada_em")
})
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @Column(nullable = false)
    private int pontuacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Dificuldade dificuldade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ModoJogo modo;

    @Column(name = "passageiros_resgatados", nullable = false)
    private int passageirosResgatados;

    @Column(name = "duracao_segundos", nullable = false)
    private long duracaoSegundos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ResultadoPartida resultado;

    @Column(name = "registrada_em", nullable = false)
    private Instant registradaEm;

    protected Partida() {
    }

    public Partida(Jogador jogador, int pontuacao, Dificuldade dificuldade, ModoJogo modo,
                   int passageirosResgatados, long duracaoSegundos, ResultadoPartida resultado,
                   Instant registradaEm) {
        this.jogador = jogador;
        this.pontuacao = pontuacao;
        this.dificuldade = dificuldade;
        this.modo = modo;
        this.passageirosResgatados = passageirosResgatados;
        this.duracaoSegundos = duracaoSegundos;
        this.resultado = resultado;
        this.registradaEm = registradaEm;
    }

    public Long getId() {
        return id;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public ModoJogo getModo() {
        return modo;
    }

    public int getPassageirosResgatados() {
        return passageirosResgatados;
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    public Instant getRegistradaEm() {
        return registradaEm;
    }
}
