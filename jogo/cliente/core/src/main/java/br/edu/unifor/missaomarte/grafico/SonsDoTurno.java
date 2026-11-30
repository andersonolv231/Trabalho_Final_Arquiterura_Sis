package br.edu.unifor.missaomarte.grafico;

import br.edu.unifor.missaomarte.service.EventoTurno;
import br.edu.unifor.missaomarte.service.ResultadoTurno;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Traduz os eventos de um turno em sons, do mesmo jeito que {@link MensagensTurno}
 * traduz em texto. A regra produz eventos; a apresentação decide como reagir.
 */
public final class SonsDoTurno {
    private static final Map<EventoTurno, Som> SONS = new EnumMap<>(EventoTurno.class);

    static {
        SONS.put(EventoTurno.PASSAGEIRO_EMBARCADO, Som.EMBARQUE);
        SONS.put(EventoTurno.COMBUSTIVEL_COLETADO, Som.COMBUSTIVEL);
        SONS.put(EventoTurno.COLISAO, Som.COLISAO);
        SONS.put(EventoTurno.NAVE_DESTRUIDA, Som.DERROTA);
        SONS.put(EventoTurno.SEM_COMBUSTIVEL, Som.DERROTA);
        SONS.put(EventoTurno.MISSAO_CUMPRIDA, Som.VITORIA);
    }

    private SonsDoTurno() {
    }

    /** Sons do turno, sem repetir o mesmo som duas vezes. */
    public static List<Som> sons(ResultadoTurno resultado) {
        List<Som> sons = new ArrayList<>();
        for (EventoTurno evento : resultado.getEventos()) {
            Som som = SONS.get(evento);
            if (som != null && !sons.contains(som)) {
                sons.add(som);
            }
        }
        return sons;
    }
}
