package it.unicam.hackhub.infrastructure.calendar;

import it.unicam.hackhub.application.port.PrenotazioneNonRiuscitaException;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica che l'adapter traduca correttamente le richieste verso il
 * Calendar esterno e il suo esito.
 */
@DisplayName("Adapter del Calendar")
class CalendarAdapterTest {

    private Mentore mentore;
    private Team team;
    private LocalDateTime domani;

    @BeforeEach
    void prepara() {
        mentore = new Mentore("sara@unicam.it", "password", "Sara Verdi");
        team = new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri"));
        domani = LocalDateTime.now().plusDays(1);
    }

    @Test
    @DisplayName("passa al Calendar email del mentore, data e durata e restituisce il link della call")
    void traduceLaRichiesta() {
        String[] email = new String[1];
        LocalDateTime[] inizio = new LocalDateTime[1];
        int[] durata = new int[1];
        ServizioCalendarEsterno servizio = new ServizioCalendarEsterno() {
            @Override
            public String prenotaSlot(String emailOrganizzatore, String titolo,
                                      LocalDateTime dataOra, int durataMinuti) {
                email[0] = emailOrganizzatore;
                inizio[0] = dataOra;
                durata[0] = durataMinuti;
                return "abc123";
            }
        };

        String link = new CalendarAdapter(servizio).prenotaCall(mentore, team, domani);

        assertEquals("sara@unicam.it", email[0]);
        assertEquals(domani, inizio[0]);
        assertEquals(CalendarAdapter.DURATA_CALL_MINUTI, durata[0]);
        assertEquals(CalendarAdapter.INDIRIZZO_CALL + "abc123", link);
    }

    @Test
    @DisplayName("uno slot non prenotato dal Calendar diventa un'eccezione")
    void prenotazioneRifiutata() {
        ServizioCalendarEsterno servizio = new ServizioCalendarEsterno() {
            @Override
            public String prenotaSlot(String emailOrganizzatore, String titolo,
                                      LocalDateTime dataOra, int durataMinuti) {
                return null;
            }
        };
        CalendarAdapter adapter = new CalendarAdapter(servizio);

        assertThrows(PrenotazioneNonRiuscitaException.class,
                () -> adapter.prenotaCall(mentore, team, domani));
    }

    @Test
    @DisplayName("il Calendar simulato rifiuta uno slot nel passato")
    void calendarSimulatoRifiutaDataPassata() {
        assertNull(new ServizioCalendarEsterno().prenotaSlot(
                "sara@unicam.it", "Call", LocalDateTime.now().minusHours(1), 30));
    }
}
