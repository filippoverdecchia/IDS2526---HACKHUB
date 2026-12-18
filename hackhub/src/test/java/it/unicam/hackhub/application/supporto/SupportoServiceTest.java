package it.unicam.hackhub.application.supporto;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.application.port.PrenotazioneNonRiuscitaException;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica i casi d'uso "Richiedi supporto", "Visualizza richieste di
 * supporto" e "Proponi una call".
 *
 * Il Calendar e' sostituito da un finto adapter che restituisce un link fisso
 * o rifiuta la prenotazione: e' il vantaggio della porta SistemaCalendar.
 */
@DisplayName("Richieste di supporto")
class SupportoServiceTest {

    private SupportoService supportoService;
    private InMemoryUtenteRepository utenteRepository;
    private InMemoryTeamRepository teamRepository;

    private Hackathon hackathon;
    private Mentore mentore;
    private Utente membro;
    private Team team;

    private boolean calendarRifiuta;
    private int prenotazioni;

    @BeforeEach
    void prepara() {
        InMemoryHackathonRepository hackathonRepository = new InMemoryHackathonRepository();
        utenteRepository = new InMemoryUtenteRepository();
        teamRepository = new InMemoryTeamRepository();
        supportoService = new SupportoService(hackathonRepository, utenteRepository, teamRepository,
                (mentoreCall, teamCall, dataOra) -> {
                    if (calendarRifiuta) {
                        throw new PrenotazioneNonRiuscitaException("slot non disponibile");
                    }
                    prenotazioni++;
                    return "https://calendar.example/call/1";
                });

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
        assertThrows(OperazioneNonAutorizzataException.class,
                () -> supportoService.trovaRichieste(hackathon.getId(), UUID.randomUUID()));
    }

    @Test
    @DisplayName("il mentore propone una call: il Calendar prenota lo slot e la richiesta passa a CALL_PROPOSTA")
    void callProposta() {
        RichiestaSupporto richiesta = richiestaInCorso();
        LocalDateTime domani = LocalDateTime.now().plusDays(1);

        RichiestaSupporto aggiornata = supportoService.proponiCall(
                hackathon.getId(), richiesta.getId(), mentore.getId(), domani);

        assertEquals(StatoRichiesta.CALL_PROPOSTA, aggiornata.getStato());
        assertEquals("https://calendar.example/call/1", aggiornata.getCall().orElseThrow().getLink());
        assertEquals(mentore, aggiornata.getCall().orElseThrow().getMentore());
    }

    @Test
    @DisplayName("una richiesta che ha gia' una call e una data passata sono rifiutate senza prenotare")
    void propostaNonValida() {
        RichiestaSupporto richiesta = richiestaInCorso();
        supportoService.proponiCall(hackathon.getId(), richiesta.getId(), mentore.getId(),
                LocalDateTime.now().plusDays(1));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> supportoService.proponiCall(hackathon.getId(), richiesta.getId(),
                                mentore.getId(), LocalDateTime.now().plusDays(2))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> supportoService.proponiCall(hackathon.getId(),
                                richiestaInCorsoAggiuntiva().getId(), mentore.getId(),
                                LocalDateTime.now().minusHours(1))));
        assertEquals(1, prenotazioni);
    }

    @Test
    @DisplayName("un mentore non assegnato non puo' proporre una call")
    void propostaDaMentoreNonAssegnato() {
        RichiestaSupporto richiesta = richiestaInCorso();

        assertThrows(OperazioneNonAutorizzataException.class,
                () -> supportoService.proponiCall(hackathon.getId(), richiesta.getId(),
                        UUID.randomUUID(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    @DisplayName("a hackathon in valutazione non si propongono call")
    void propostaFuoriFase() {
        RichiestaSupporto richiesta = richiestaInCorso();
        hackathon.passaAlProssimoStato();

        assertThrows(IllegalStateException.class,
                () -> supportoService.proponiCall(hackathon.getId(), richiesta.getId(),
                        mentore.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    @DisplayName("se il Calendar non prenota lo slot la richiesta resta aperta")
    void calendarNonDisponibile() {
        RichiestaSupporto richiesta = richiestaInCorso();
        calendarRifiuta = true;

        assertThrows(PrenotazioneNonRiuscitaException.class,
                () -> supportoService.proponiCall(hackathon.getId(), richiesta.getId(),
                        mentore.getId(), LocalDateTime.now().plusDays(1)));
        assertEquals(StatoRichiesta.APERTA, richiesta.getStato());
        assertTrue(richiesta.getCall().isEmpty());
    }

    /** Porta l'hackathon in corso e registra una richiesta del team. */
    private RichiestaSupporto richiestaInCorso() {
        hackathon.passaAlProssimoStato();
        return supportoService.richiedi(hackathon.getId(), membro.getId(), "Aiuto con il deploy");
    }

    /** Seconda richiesta dello stesso team, con l'hackathon gia' in corso. */
    private RichiestaSupporto richiestaInCorsoAggiuntiva() {
        return supportoService.richiedi(hackathon.getId(), membro.getId(), "Altra domanda");
    }
}
