package it.unicam.hackhub.infrastructure.calendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Simula l'API di un servizio di calendario di terze parti.
 *
 * E' l'"Adaptee" del pattern Adapter: lavora con email, titolo e durata
 * dell'evento e segnala il fallimento restituendo null, invece di usare i
 * concetti e le eccezioni dell'applicazione. Non dipende da nessuna classe
 * del progetto.
 *
 * La prenotazione e' simulata: viene rifiutata solo se i dati non sono validi.
 */
public class ServizioCalendarEsterno {

    private static final Logger LOG = LoggerFactory.getLogger(ServizioCalendarEsterno.class);

    /**
     * Prenota uno slot sul calendario dell'organizzatore dell'evento.
     *
     * @return il codice della prenotazione, oppure null se lo slot non e' stato prenotato
     */
    public String prenotaSlot(String emailOrganizzatoreEvento, String titolo,
                              LocalDateTime inizio, int durataMinuti) {
        if (emailOrganizzatoreEvento == null || inizio == null || durataMinuti <= 0
                || inizio.isBefore(LocalDateTime.now())) {
            return null;
        }
        String codice = UUID.randomUUID().toString().substring(0, 8);
        LOG.info("Calendar simulato: {} il {} (prenotazione {})", titolo, inizio, codice);
        return codice;
    }
}
