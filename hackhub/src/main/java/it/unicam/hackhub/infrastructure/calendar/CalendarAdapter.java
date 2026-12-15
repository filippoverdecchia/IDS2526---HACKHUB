package it.unicam.hackhub.infrastructure.calendar;

import it.unicam.hackhub.application.port.PrenotazioneNonRiuscitaException;
import it.unicam.hackhub.application.port.SistemaCalendar;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;

/**
 * "Adapter" del pattern Adapter (variante a oggetti, per composizione).
 *
 * Implementa la porta SistemaCalendar e traduce ogni richiesta nell'API del
 * servizio esterno:
 * - dal mentore e dal team ricava email e titolo dell'evento;
 * - fissa la durata della call;
 * - trasforma il codice di prenotazione nel link della call, e il null del
 *   servizio esterno in un'eccezione.
 */
public class CalendarAdapter implements SistemaCalendar {

    static final int DURATA_CALL_MINUTI = 30;
    static final String INDIRIZZO_CALL = "https://calendar.hackhub.example/call/";

    private final ServizioCalendarEsterno servizioEsterno;

    public CalendarAdapter(ServizioCalendarEsterno servizioEsterno) {
        this.servizioEsterno = servizioEsterno;
    }

    @Override
    public String prenotaCall(Mentore mentore, Team team, LocalDateTime dataOra) {
        String titolo = "Call di supporto: " + mentore.getNome() + " con il team " + team.getNome();
        String codice = servizioEsterno.prenotaSlot(
                mentore.getEmail(), titolo, dataOra, DURATA_CALL_MINUTI);
        if (codice == null) {
            throw new PrenotazioneNonRiuscitaException(
                    "Il Calendar non ha prenotato la call per il team " + team.getNome());
        }
        return INDIRIZZO_CALL + codice;
    }
}
