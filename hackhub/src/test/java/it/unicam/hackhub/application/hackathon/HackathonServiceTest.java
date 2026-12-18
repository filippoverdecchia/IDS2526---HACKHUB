package it.unicam.hackhub.application.hackathon;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.application.port.PagamentoNonRiuscitoException;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.hackathon.HackathonStateType;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryHackathonRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryStaffRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryTeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica i casi d'uso del service degli hackathon: la creazione, con il
 * caricamento dello staff, l'aggiunta di un mentore, l'avanzamento di fase e
 * la proclamazione del vincitore con l'erogazione del premio.
 *
 * Il sistema di pagamento e' sostituito da un finto adapter che registra i
 * pagamenti richiesti e, se serve, li rifiuta: e' un vantaggio diretto della
 * porta SistemaPagamento, che rende il service indipendente dal servizio reale.
 */
@DisplayName("Service degli hackathon")
class HackathonServiceTest {

    private HackathonService hackathonService;

    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Mentore secondoMentore;
    private InMemoryTeamRepository teamRepository;

    /** Pagamenti richiesti al finto sistema di pagamento. */
    private final List<BigDecimal> pagamenti = new ArrayList<>();
    private boolean pagamentoRifiutato;

    @BeforeEach
    void prepara() {
        InMemoryStaffRepository staffRepository = new InMemoryStaffRepository();
        teamRepository = new InMemoryTeamRepository();
        hackathonService = new HackathonService(
                new InMemoryHackathonRepository(), staffRepository, teamRepository,
                (team, premio) -> {
                    if (pagamentoRifiutato) {
                        throw new PagamentoNonRiuscitoException("pagamento rifiutato");
                    }
                    pagamenti.add(premio);
                });

        organizzatore = (Organizzatore) staffRepository.salva(
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi"));
        giudice = (Giudice) staffRepository.salva(
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"));
        mentore = (Mentore) staffRepository.salva(
                new Mentore("sara@unicam.it", "password", "Sara Verdi"));
        secondoMentore = (Mentore) staffRepository.salva(
                new Mentore("paolo@unicam.it", "password", "Paolo Neri"));
    }

    private DatiHackathon dati(List<UUID> idMentori) {
        return new DatiHackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore.getId(), giudice.getId(), idMentori);
    }

    @Test
    @DisplayName("con dati validi l'hackathon nasce in fase di iscrizione con i suoi mentori")
    void creaHackathon() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId(), secondoMentore.getId())));

        assertEquals(HackathonStateType.IN_ISCRIZIONE, creato.tipoStato());
        assertEquals(2, creato.getMentori().size());
    }

    @Test
    @DisplayName("lo stesso mentore indicato due volte e' rifiutato")
    void mentoreDuplicato() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(mentore.getId(), mentore.getId()))));
    }

    @Test
    @DisplayName("un mentore inesistente e' rifiutato")
    void mentoreInesistente() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(mentore.getId(), UUID.randomUUID()))));
    }

    @Test
    @DisplayName("un membro dello staff senza il ruolo di mentore e' rifiutato")
    void ruoloSbagliato() {
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.crea(dati(List.of(giudice.getId()))));
    }

    @Test
    @DisplayName("l'organizzatore aggiunge un mentore esistente")
    void aggiungeMentore() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId())));

        Hackathon aggiornato = hackathonService.aggiungiMentore(
                creato.getId(), organizzatore.getId(), secondoMentore.getId());

        assertEquals(2, aggiornato.getMentori().size());
    }

    @Test
    @DisplayName("non si puo' aggiungere come mentore un membro con un altro ruolo")
    void aggiungeMentoreConRuoloSbagliato() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId())));

        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.aggiungiMentore(
                        creato.getId(), organizzatore.getId(), giudice.getId()));
    }

    @Test
    @DisplayName("l'organizzatore fa avanzare l'hackathon alla fase successiva")
    void avanzaFase() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId())));

        Hackathon aggiornato = hackathonService.avanzaFase(creato.getId(), organizzatore.getId());

        assertEquals(HackathonStateType.IN_CORSO, aggiornato.tipoStato());
    }

    @Test
    @DisplayName("chi non e' l'organizzatore non puo' far avanzare l'hackathon")
    void avanzaFaseNonOrganizzatore() {
        Hackathon creato = hackathonService.crea(dati(List.of(mentore.getId())));

        assertThrows(OperazioneNonAutorizzataException.class,
                () -> hackathonService.avanzaFase(creato.getId(), giudice.getId()));
        assertEquals(HackathonStateType.IN_ISCRIZIONE, creato.tipoStato());
    }

    @Test
    @DisplayName("la proclamazione eroga il premio al vincitore e conclude l'hackathon")
    void proclamaVincitore() {
        Team team = teamConSottomissioneValutata();
        Hackathon hackathon = hackathonService.trovaTutti().get(0);

        Hackathon concluso = hackathonService.proclamaVincitore(
                hackathon.getId(), organizzatore.getId(), team.getId());

        assertEquals(HackathonStateType.CONCLUSO, concluso.tipoStato());
        assertEquals(team, concluso.getVincitore().orElseThrow());
        assertEquals(List.of(new BigDecimal("1000")), pagamenti);
    }

    @Test
    @DisplayName("se il pagamento fallisce l'hackathon resta in valutazione senza vincitore")
    void pagamentoNonRiuscito() {
        Team team = teamConSottomissioneValutata();
        Hackathon hackathon = hackathonService.trovaTutti().get(0);
        pagamentoRifiutato = true;

        assertThrows(PagamentoNonRiuscitoException.class,
                () -> hackathonService.proclamaVincitore(
                        hackathon.getId(), organizzatore.getId(), team.getId()));
        assertEquals(HackathonStateType.IN_VALUTAZIONE, hackathon.tipoStato());
        assertTrue(hackathon.getVincitore().isEmpty());
    }

    @Test
    @DisplayName("se la proclamazione non e' ammessa il premio non viene erogato")
    void nessunPagamentoSeLaVerificaFallisce() {
        Team team = teamConSottomissioneValutata();
        Hackathon hackathon = hackathonService.trovaTutti().get(0);

        assertThrows(OperazioneNonAutorizzataException.class,
                () -> hackathonService.proclamaVincitore(
                        hackathon.getId(), giudice.getId(), team.getId()));
        assertTrue(pagamenti.isEmpty());
    }

    /**
     * Crea un hackathon con un team iscritto la cui sottomissione e' gia'
     * valutata, e lo lascia in fase di valutazione.
     */
    private Team teamConSottomissioneValutata() {
        Hackathon hackathon = hackathonService.crea(dati(List.of(mentore.getId())));
        Team team = teamRepository.salva(new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri")));

        hackathonService.iscriviTeam(hackathon.getId(), team.getId());
        hackathonService.avanzaFase(hackathon.getId(), organizzatore.getId());
        hackathon.aggiungiSottomissione(team, new Sottomissione("Titolo", "Contenuto"));
        hackathonService.avanzaFase(hackathon.getId(), organizzatore.getId());
        hackathon.valutaSottomissione(team, new Valutazione("Ottimo", 9, giudice));
        return team;
    }
}
