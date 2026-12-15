package it.unicam.hackhub.application.port;

import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;

/**
 * Porta verso il Calendar esterno a cui la piattaforma delega la
 * prenotazione delle call fra mentore e team.
 *
 * E' l'interfaccia "Target" del pattern Adapter, come SistemaPagamento: il
 * service la usa con i concetti del dominio e non conosce l'API del
 * servizio esterno, adattata in infrastructure da CalendarAdapter.
 */
public interface SistemaCalendar {

    /**
     * Prenota lo slot della call e restituisce il link per partecipare.
     *
     * @throws PrenotazioneNonRiuscitaException se il Calendar non prenota lo slot
     */
    String prenotaCall(Mentore mentore, Team team, LocalDateTime dataOra);
}
