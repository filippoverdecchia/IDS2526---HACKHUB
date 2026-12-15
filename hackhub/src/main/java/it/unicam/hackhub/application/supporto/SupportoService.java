package it.unicam.hackhub.application.supporto;

import it.unicam.hackhub.application.port.HackathonRepository;
import it.unicam.hackhub.application.port.SistemaCalendar;
import it.unicam.hackhub.application.port.TeamRepository;
import it.unicam.hackhub.application.port.UtenteRepository;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Logica dei casi d'uso "Richiedi supporto", "Visualizza richieste di
 * supporto" e "Proponi una call".
 *
 * Il service carica le entita' e chiama il dominio: la fase in cui una
 * richiesta e' ammessa la decide lo stato dell'hackathon, il controllo sul
 * mentore lo fa l'hackathon, che conosce il proprio staff.
 */
public class SupportoService {

    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;
    private final TeamRepository teamRepository;
    private final SistemaCalendar sistemaCalendar;

    public SupportoService(HackathonRepository hackathonRepository,
                           UtenteRepository utenteRepository,
                           TeamRepository teamRepository,
                           SistemaCalendar sistemaCalendar) {
        this.hackathonRepository = hackathonRepository;
        this.utenteRepository = utenteRepository;
        this.teamRepository = teamRepository;
        this.sistemaCalendar = sistemaCalendar;
    }

    /**
     * Registra la richiesta di supporto del team a cui appartiene l'utente.
     *
     * @throws IllegalArgumentException se hackathon o utente non esistono, se
     *                                  l'utente non ha un team, se la descrizione
     *                                  e' vuota o se il team non e' iscritto
     * @throws IllegalStateException    se l'hackathon non e' in corso
     */
    public RichiestaSupporto richiedi(UUID idHackathon, UUID idUtente, String descrizione) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        Utente utente = utenteRepository.trovaPerId(idUtente)
                .orElseThrow(() -> new IllegalArgumentException("Utente non trovato: " + idUtente));
        Team team = teamRepository.trovaPerMembro(utente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "L'utente non appartiene a nessun team"));

        RichiestaSupporto richiesta = new RichiestaSupporto(team, descrizione);
        hackathon.aggiungiRichiestaSupporto(richiesta);
        hackathonRepository.salva(hackathon);

        return richiesta;
    }

    /**
     * Restituisce le richieste di supporto di un hackathon a un suo mentore.
     *
     * @throws IllegalArgumentException se l'hackathon non esiste o il mentore
     *                                  non e' assegnato all'hackathon
     */
    public List<RichiestaSupporto> trovaRichieste(UUID idHackathon, UUID idMentore) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        hackathon.verificaMentore(idMentore);
        return hackathon.getRichiesteSupporto();
    }

    /**
     * Propone una call in risposta a una richiesta di supporto.
     *
     * Prima si verifica tutto, poi si prenota lo slot sul Calendar, infine si
     * registra la call: se il Calendar fallisce la richiesta resta aperta.
     *
     * @throws IllegalArgumentException se l'hackathon o la richiesta non esistono,
     *                                  se il mentore non e' assegnato, se la richiesta
     *                                  ha gia' una call o la data non e' futura
     * @throws IllegalStateException    se l'hackathon non e' in corso
     * @throws it.unicam.hackhub.application.port.PrenotazioneNonRiuscitaException
     *                                  se il Calendar non prenota lo slot
     */
    public RichiestaSupporto proponiCall(UUID idHackathon, UUID idRichiesta,
                                         UUID idMentore, LocalDateTime dataOra) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        Mentore mentore = hackathon.verificaMentore(idMentore);
        RichiestaSupporto richiesta = hackathon.verificaPropostaCall(idRichiesta, dataOra);

        Team team = richiesta.getTeam();
        String link = sistemaCalendar.prenotaCall(mentore, team, dataOra);
        richiesta.proponiCall(mentore, dataOra, link);
        hackathonRepository.salva(hackathon);

        return richiesta;
    }

    // ===== metodi di supporto =====

    private Hackathon caricaHackathon(UUID idHackathon) {
        return hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Hackathon non trovato: " + idHackathon));
    }
}
