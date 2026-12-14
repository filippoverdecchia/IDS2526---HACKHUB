package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Dati in ingresso per aggiungere un mentore a un hackathon. */
public record AggiungiMentoreRequest(

        @NotNull(message = "l'organizzatore e' obbligatorio")
        UUID idOrganizzatore,

        @NotNull(message = "il mentore e' obbligatorio")
        UUID idMentore
) {
}
