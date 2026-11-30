package br.edu.unifor.missaomarte.servidor.partida.dto;

import br.edu.unifor.missaomarte.servidor.partida.Dificuldade;
import br.edu.unifor.missaomarte.servidor.partida.ModoJogo;
import br.edu.unifor.missaomarte.servidor.partida.ResultadoPartida;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Resultado enviado pelo cliente. Os campos são objetos ({@code Integer},
 * {@code Long}) e não primitivos: assim um campo ausente vira erro de
 * validação, em vez de virar 0 sem aviso. {@code modo} é opcional (padrão CLASSICO).
 */
public record RegistrarPartidaRequest(
        @NotNull(message = "informe a pontuação")
        @Min(value = 0, message = "a pontuação não pode ser negativa")
        Integer pontuacao,

        @NotNull(message = "informe a dificuldade (FACIL, MEDIO ou DIFICIL)")
        Dificuldade dificuldade,

        ModoJogo modo,

        @NotNull(message = "informe os passageiros resgatados")
        @Min(value = 0, message = "os passageiros resgatados não podem ser negativos")
        @Max(value = 5, message = "a nave leva no máximo 5 passageiros")
        Integer passageirosResgatados,

        @NotNull(message = "informe a duração")
        @Min(value = 0, message = "a duração não pode ser negativa")
        Long duracaoSegundos,

        @NotNull(message = "informe o resultado (VITORIA, DERROTA ou ABORTADA)")
        ResultadoPartida resultado) {

    public ModoJogo modoOuPadrao() {
        return modo == null ? ModoJogo.CLASSICO : modo;
    }
}
