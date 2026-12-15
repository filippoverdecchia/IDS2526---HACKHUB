package it.unicam.hackhub.application.supporto;

import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import it.unicam.hackhub.domain.supporto.StatoRichiesta;
import it.unicam.hackhub.domain.team.Team;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryHackathonRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryTeamRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryUtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Verifica i casi d'uso "Richiedi supporto" e "Visualizza richieste di supporto". */
@DisplayName("Richieste di supporto")
class SupportoServiceTest {

    private SupportoService supportoService;
    private InMemoryUtenteRepository utenteRepository;
    private InMemoryTeamRepository teamRepository;

    private Hackathon hackathon;
    private Mentore mentore;
    private Utente membro;
    private Team team;

    @BeforeEach
    void prepara() {
        InMemoryHackathonRepository hackathonRepository = new InMemoryHackathonRepository();
        utenteRepository = new InMemoryUtenteRepository();
        teamRepository = new InMemoryTeamRepository();
        supportoService = new SupportoService(hackathonRepository, utenteRepository, teamRepository);

        mentore = new Mentore("sara@unicam.it", "password", "Sara Verdi");
        hackathon = hackathonRepository.salva(new Hackathon(
                "AI Challenge 2027", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi"),
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"),
                List.of(mentore)));

        membro = utenteRepository.salva(new Utente("luca@studenti.unicam.it", "password", "Luca Neri"));
        team = teamRepository.salva(new Team("I Byte Perduti", membro));
        hackathon.iscriviTeam(team);
    }

    @Test
    @DisplayName("a hackathon in corso il membro del team invia una richiesta, che nasce aperta")
    void richiestaRegistrata() {
        hackathon.passaAlProssimoStato();

        RichiestaSupporto richiesta = supportoService.richiedi(
                hackathon.getId(), membro.getId(), "Non riusciamo a collegare il database");

        assertEquals(StatoRichiesta.APERTA, richiesta.getStato());
        assertEquals(team, richiesta.getTeam());
        assertEquals(1, hackathon.getRichiesteSupporto().size());
    }

    @Test
    @DisplayName("prima dell'inizio dell'hackathon la richiesta e' rifiutata")
    void hackathonNonInCorso() {
        assertThrows(IllegalStateException.class,
                () -> supportoService.richiedi(hackathon.getId(), membro.getId(), "Aiuto"));
    }

    @Test
    @DisplayName("una richiesta senza descrizione e' rifiutata")
    void descrizioneVuota() {
        hackathon.passaAlProssimoStato();

        assertThrows(IllegalArgumentException.class,
                () -> supportoService.richiedi(hackathon.getId(), membro.getId(), " "));
    }

    @Test
    @DisplayName("un utente senza team o con un team non iscritto non puo' chiedere supporto")
    void teamAssenteONonIscritto() {
        hackathon.passaAlProssimoStato();
        Utente senzaTeam = utenteRepository.salva(
                new Utente("giulia@studenti.unicam.it", "password", "Giulia Blu"));
        Utente altroMembro = utenteRepository.salva(
                new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli"));
        teamRepository.salva(new Team("Non iscritti", altroMembro));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> supportoService.richiedi(hackathon.getId(), senzaTeam.getId(), "Aiuto")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> supportoService.richiedi(hackathon.getId(), altroMembro.getId(), "Aiuto")));
    }

    @Test
    @DisplayName("il mentore dell'hackathon vede le richieste di supporto")
    void mentoreVedeLeRichieste() {
        hackathon.passaAlProssimoStato();
        supportoService.richiedi(hackathon.getId(), membro.getId(), "Aiuto con il deploy");

        List<RichiestaSupporto> richieste = supportoService.trovaRichieste(hackathon.getId(), mentore.getId());

        assertEquals(1, richieste.size());
    }

    @Test
    @DisplayName("un mentore non assegnato all'hackathon non vede le richieste")
    void mentoreNonAssegnato() {
        assertThrows(IllegalArgumentException.class,
                () -> supportoService.trovaRichieste(hackathon.getId(), UUID.randomUUID()));
    }
}
