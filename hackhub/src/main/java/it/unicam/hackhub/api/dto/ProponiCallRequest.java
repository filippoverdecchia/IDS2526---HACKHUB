package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/** Dati in ingresso per proporre una call in risposta a una richiesta di supporto. */
public record ProponiCallRequest(

        @NotNull(message = "il mentore e' obbligatorio")
        UUID idMentore,

        @NotNull(message = "data e ora della call sono obbligatorie")
        LocalDateTime dataOra
) {
}
