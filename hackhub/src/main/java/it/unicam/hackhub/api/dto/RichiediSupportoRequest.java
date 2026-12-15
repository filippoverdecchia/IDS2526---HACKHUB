package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Dati in ingresso per la richiesta di supporto di un membro del team. */
public record RichiediSupportoRequest(

        @NotNull(message = "l'utente e' obbligatorio")
        UUID idUtente,

        @NotBlank(message = "la descrizione e' obbligatoria")
        String descrizione
) {
}
