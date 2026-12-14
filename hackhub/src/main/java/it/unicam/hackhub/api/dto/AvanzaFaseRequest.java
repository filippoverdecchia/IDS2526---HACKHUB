package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Dati in ingresso per far avanzare un hackathon alla fase successiva. */
public record AvanzaFaseRequest(

        @NotNull(message = "l'organizzatore e' obbligatorio")
        UUID idOrganizzatore
) {
}
