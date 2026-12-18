package it.unicam.hackhub.application.segnalazione;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryHackathonRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryTeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Verifica i casi d'uso "Segnala violazione regolamento" e "Visualizza segnalazioni". */
@DisplayName("Segnalazioni di violazione del regolamento")
class SegnalazioneServiceTest {

    private SegnalazioneService segnalazioneService;
    private InMemoryTeamRepository teamRepository;

    private Hackathon hackathon;
    private Organizzatore organizzatore;
    private Mentore mentore;
    private Team team;

    @BeforeEach
    void prepara() {
        InMemoryHackathonRepository hackathonRepository = new InMemoryHackathonRepository();
        teamRepository = new InMemoryTeamRepository();
        segnalazioneService = new SegnalazioneService(hackathonRepository, teamRepository);

        organizzatore = new Organizzatore("anna@unicam.it", "password", "Anna Rossi");
        mentore = new Mentore("sara@unicam.it", "password", "Sara Verdi");
        hackathon = hackathonRepository.salva(new Hackathon(
                "AI Challenge 2027", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore,
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"),
                List.of(mentore)));

        team = teamRepository.salva(new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri")));
        hackathon.iscriviTeam(team);
    }

    @Test
    @DisplayName("in corso e in valutazione il mentore segnala un team e l'organizzatore lo vede")
    void segnalazioneRegistrataEVisibile() {
        hackathon.passaAlProssimoStato();
        segnalazioneService.segnala(hackathon.getId(), mentore.getId(), team.getId(), "Codice copiato");
        hackathon.passaAlProssimoStato();
        segnalazioneService.segnala(hackathon.getId(), mentore.getId(), team.getId(), "Consegna dopo la scadenza");

        List<Segnalazione> segnalazioni =
                segnalazioneService.trovaSegnalazioni(hackathon.getId(), organizzatore.getId());

        assertEquals(2, segnalazioni.size());
        assertEquals(mentore, segnalazioni.get(0).getMentore());
    }

    @Test
    @DisplayName("durante le iscrizioni non si inviano segnalazioni")
    void faseSbagliata() {
        assertThrows(IllegalStateException.class,
                () -> segnalazioneService.segnala(hackathon.getId(), mentore.getId(), team.getId(), "Motivo"));
    }

    @Test
    @DisplayName("motivazione vuota, mentore non assegnato e team non iscritto sono rifiutati")
    void datiNonValidi() {
        hackathon.passaAlProssimoStato();
        Team nonIscritto = teamRepository.salva(new Team("Estranei",
                new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli")));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> segnalazioneService.segnala(hackathon.getId(), mentore.getId(), team.getId(), " ")),
                () -> assertThrows(OperazioneNonAutorizzataException.class,
                        () -> segnalazioneService.segnala(hackathon.getId(), UUID.randomUUID(), team.getId(), "Motivo")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> segnalazioneService.segnala(hackathon.getId(), mentore.getId(), nonIscritto.getId(), "Motivo")));
        assertTrue(hackathon.getSegnalazioni().isEmpty());
    }

    @Test
    @DisplayName("solo l'organizzatore dell'hackathon vede le segnalazioni")
    void soloOrganizzatore() {
        assertThrows(OperazioneNonAutorizzataException.class,
                () -> segnalazioneService.trovaSegnalazioni(hackathon.getId(), mentore.getId()));
    }
}
