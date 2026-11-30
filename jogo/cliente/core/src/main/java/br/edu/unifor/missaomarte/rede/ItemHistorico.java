package br.edu.unifor.missaomarte.rede;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Uma partida do histórico do jogador ({@code GET /api/partidas/minhas}). */
public final class ItemHistorico {
    private final String data;
    private final String resultado;
    private final String dificuldade;
    private final String modo;
    private final int pontuacao;
    private final long duracaoSegundos;

    public ItemHistorico(String data, String resultado, String dificuldade, String modo, int pontuacao,
                         long duracaoSegundos) {
        this.data = data;
        this.resultado = resultado;
        this.dificuldade = dificuldade;
        this.modo = modo;
        this.pontuacao = pontuacao;
        this.duracaoSegundos = duracaoSegundos;
    }

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    /** Data do servidor (ISO-8601 em UTC) no fuso do aparelho, como "29/11 21:54". */
    public static String formatarData(String iso, ZoneId fuso) {
        if (iso == null) {
            return "";
        }
        try {
            return FORMATO.format(Instant.parse(iso).atZone(fuso));
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    public String getDataFormatada() {
        return formatarData(data, ZoneId.systemDefault());
    }

    public String getData() {
        return data;
    }

    public String getResultado() {
        return resultado;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public String getModo() {
        return modo;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }
}
