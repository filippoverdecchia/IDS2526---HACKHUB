package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Dati in ingresso per proclamare il team vincitore di un hackathon. */
public record ProclamaVincitoreRequest(

        @NotNull(message = "l'organizzatore e' obbligatorio")
        UUID idOrganizzatore,

        @NotNull(message = "il team vincitore e' obbligatorio")
        UUID idTeam
) {
}
