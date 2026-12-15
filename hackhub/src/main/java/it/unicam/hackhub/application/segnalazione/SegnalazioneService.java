package it.unicam.hackhub.application.segnalazione;

import it.unicam.hackhub.application.port.HackathonRepository;
import it.unicam.hackhub.application.port.TeamRepository;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.team.Team;

import java.util.List;
import java.util.UUID;

/**
 * Logica dei casi d'uso "Segnala violazione regolamento" e "Visualizza
 * segnalazioni".
 *
 * Il mentore segnala, l'organizzatore dell'hackathon legge: i controlli su
 * chi chiede li fa l'hackathon, quelli sulla fase li fa il suo stato.
 */
public class SegnalazioneService {

    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;

    public SegnalazioneService(HackathonRepository hackathonRepository,
                               TeamRepository teamRepository) {
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
    }

    /**
     * Registra la segnalazione di un mentore contro un team dell'hackathon.
     *
     * @throws IllegalArgumentException se hackathon o team non esistono, se il
     *                                  mentore non e' assegnato, se la motivazione
     *                                  e' vuota o se il team non e' iscritto
     * @throws IllegalStateException    se l'hackathon non e' in corso ne' in valutazione
     */
    public Segnalazione segnala(UUID idHackathon, UUID idMentore, UUID idTeam, String motivazione) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        Mentore mentore = hackathon.verificaMentore(idMentore);
        Team team = teamRepository.trovaPerId(idTeam)
                .orElseThrow(() -> new IllegalArgumentException("Team non trovato: " + idTeam));

        Segnalazione segnalazione = new Segnalazione(team, mentore, motivazione);
        hackathon.aggiungiSegnalazione(segnalazione);
        hackathonRepository.salva(hackathon);

        return segnalazione;
    }

    /**
     * Restituisce le segnalazioni di un hackathon al suo organizzatore.
     *
     * @throws IllegalArgumentException se l'hackathon non esiste o chi chiede
     *                                  non ne e' l'organizzatore
     */
    public List<Segnalazione> trovaSegnalazioni(UUID idHackathon, UUID idOrganizzatore) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        hackathon.verificaOrganizzatore(idOrganizzatore);
        return hackathon.getSegnalazioni();
    }

    // ===== metodi di supporto =====

    private Hackathon caricaHackathon(UUID idHackathon) {
        return hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Hackathon non trovato: " + idHackathon));
    }
}
