package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenziali per l'accesso alla piattaforma. */
public record AccediRequest(

        @NotBlank(message = "l'email e' obbligatoria")
        String email,

        @NotBlank(message = "la password e' obbligatoria")
        String password
) {
}
