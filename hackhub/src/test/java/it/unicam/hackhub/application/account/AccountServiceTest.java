package it.unicam.hackhub.application.account;

import it.unicam.hackhub.domain.staff.Account;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryStaffRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryUtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Verifica i casi d'uso "Registrati" e "Accedi" con i loro scenari alternativi. */
@DisplayName("Registrazione e accesso")
class AccountServiceTest {

    private AccountService accountService;
    private InMemoryUtenteRepository utenteRepository;
    private Giudice giudice;

    @BeforeEach
    void prepara() {
        utenteRepository = new InMemoryUtenteRepository();
        InMemoryStaffRepository staffRepository = new InMemoryStaffRepository();
        accountService = new AccountService(utenteRepository, staffRepository);

        giudice = (Giudice) staffRepository.salva(
                new Giudice("marco@unicam.it", "segreta", "Marco Bianchi"));
    }

    @Test
    @DisplayName("un visitatore si registra e diventa un utente")
    void registraUtente() {
        Utente utente = accountService.registra("Luca Neri", "luca@studenti.unicam.it", "password");

        assertEquals("Luca Neri", utente.getNome());
        assertTrue(utenteRepository.trovaPerId(utente.getId()).isPresent());
    }

    @Test
    @DisplayName("un'email gia' registrata e' rifiutata, anche con maiuscole diverse")
    void emailGiaRegistrata() {
        accountService.registra("Luca Neri", "luca@studenti.unicam.it", "password");

        assertThrows(IllegalArgumentException.class,
                () -> accountService.registra("Altro", "LUCA@studenti.unicam.it", "password"));
    }

    @Test
    @DisplayName("la registrazione senza password e' rifiutata")
    void datiMancanti() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.registra("Luca Neri", "luca@studenti.unicam.it", " "));
    }

    @Test
    @DisplayName("un utente registrato accede con le sue credenziali")
    void accessoUtente() {
        Utente utente = accountService.registra("Luca Neri", "luca@studenti.unicam.it", "password");

        Account account = accountService.accedi("luca@studenti.unicam.it", "password");

        assertEquals(utente.getId(), account.getId());
    }

    @Test
    @DisplayName("un membro dello staff accede con le sue credenziali")
    void accessoStaff() {
        Account account = accountService.accedi("marco@unicam.it", "segreta");

        assertEquals(giudice.getId(), account.getId());
    }

    @Test
    @DisplayName("password errata ed email sconosciuta sono rifiutate")
    void credenzialiNonValide() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> accountService.accedi("marco@unicam.it", "sbagliata")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> accountService.accedi("nessuno@unicam.it", "segreta")));
    }
}
