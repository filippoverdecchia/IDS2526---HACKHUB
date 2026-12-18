package it.unicam.hackhub.domain.staff;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Verifica la gestione della password di un account. */
@DisplayName("Credenziali dell'account")
class AccountTest {

    @Test
    @DisplayName("la password giusta e' riconosciuta, quella sbagliata no")
    void verificaPassword() {
        Utente utente = new Utente("luca@studenti.unicam.it", "segreta", "Luca Neri");

        assertAll(
                () -> assertTrue(utente.verificaPassword("segreta")),
                () -> assertFalse(utente.verificaPassword("Segreta")),
                () -> assertFalse(utente.verificaPassword(null)));
    }

    @Test
    @DisplayName("un account senza password non si puo' creare")
    void passwordObbligatoria() {
        assertThrows(IllegalArgumentException.class,
                () -> new Utente("luca@studenti.unicam.it", " ", "Luca Neri"));
    }
}
