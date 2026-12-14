package it.unicam.hackhub.api.dto;

import it.unicam.hackhub.domain.staff.Account;
import it.unicam.hackhub.domain.staff.MembroStaff;

import java.util.UUID;

/**
 * Dati di un account esposti al client, senza la password.
 *
 * Il tipo vale UTENTE per i partecipanti e il ruolo (ORGANIZZATORE, GIUDICE,
 * MENTORE) per i membri dello staff: e' cio' che serve al client per sapere
 * quali funzioni mostrare dopo l'accesso.
 */
public record AccountResponse(
        UUID id,
        String nome,
        String email,
        String tipo
) {

    public static AccountResponse da(Account account) {
        String tipo = account instanceof MembroStaff membro
                ? membro.ruolo().name()
                : "UTENTE";
        return new AccountResponse(account.getId(), account.getNome(), account.getEmail(), tipo);
    }
}
