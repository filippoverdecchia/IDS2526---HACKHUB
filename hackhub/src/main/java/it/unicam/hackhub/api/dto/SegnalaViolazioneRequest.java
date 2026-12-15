package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Dati in ingresso per la segnalazione di una violazione del regolamento. */
public record SegnalaViolazioneRequest(

        @NotNull(message = "il mentore e' obbligatorio")
        UUID idMentore,

        @NotNull(message = "il team segnalato e' obbligatorio")
        UUID idTeam,

        @NotBlank(message = "la motivazione e' obbligatoria")
        String motivazione
) {
}
