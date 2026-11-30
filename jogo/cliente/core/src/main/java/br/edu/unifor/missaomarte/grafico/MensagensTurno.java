package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.service.EventoTurno;
import br.edu.unifor.missaomarte.service.ResultadoTurno;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Texto de cada evento do turno. A fonte padrão da libGDX tem os acentos do português. */
public final class MensagensTurno {
    private static final Map<EventoTurno, String> TEXTOS = new EnumMap<>(EventoTurno.class);

    static {
        TEXTOS.put(EventoTurno.PASSAGEIRO_EMBARCADO, "Passageiro embarcado!");
        TEXTOS.put(EventoTurno.SEM_PASSAGEIRO, "Não há passageiro aqui.");
        TEXTOS.put(EventoTurno.NAVE_CHEIA, "Nave cheia.");
        TEXTOS.put(EventoTurno.COLISAO, "Colisão! Você perdeu uma vida.");
        TEXTOS.put(EventoTurno.NAVE_DESTRUIDA, "Nave destruída. Fim de jogo.");
        TEXTOS.put(EventoTurno.SEM_COMBUSTIVEL, "Sem combustível. Fim de jogo.");
        TEXTOS.put(EventoTurno.TODOS_RESGATADOS, "Todos resgatados! Volte para a plataforma L.");
        TEXTOS.put(EventoTurno.MISSAO_CUMPRIDA, "Missão cumprida!");
        TEXTOS.put(EventoTurno.MISSAO_ABORTADA, "Missão abortada.");
        TEXTOS.put(EventoTurno.COMBUSTIVEL_COLETADO, "Célula de combustível coletada!");
    }

    private MensagensTurno() {
    }

    public static String descrever(ResultadoTurno resultado) {
        return resultado.getEventos().stream()
                .map(evento -> TEXTOS.getOrDefault(evento, evento.name()))
                .collect(Collectors.joining(" "));
    }
}
