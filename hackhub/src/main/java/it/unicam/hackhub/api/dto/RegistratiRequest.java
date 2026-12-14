package it.unicam.hackhub.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Dati in ingresso per la registrazione di un utente. */
public record RegistratiRequest(

        @NotBlank(message = "il nome e' obbligatorio")
        String nome,

        @NotBlank(message = "l'email e' obbligatoria")
        @Email(message = "l'email non e' valida")
        String email,

        @NotBlank(message = "la password e' obbligatoria")
        String password
) {
}
