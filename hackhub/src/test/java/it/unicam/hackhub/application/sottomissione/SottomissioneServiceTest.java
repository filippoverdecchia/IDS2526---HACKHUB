package it.unicam.hackhub.application.sottomissione;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica il caso d'uso "Visualizza sottomissioni": le sottomissioni di un
 * hackathon le vede solo lo staff assegnato a quell'evento.
 */
@DisplayName("Visualizza sottomissioni")
class SottomissioneServiceTest {

    private SottomissioneService sottomissioneService;
    private InMemoryHackathonRepository hackathonRepository;

    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Mentore mentoreNonAssegnato;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void prepara() {
        hackathonRepository = new InMemoryHackathonRepository();
        InMemoryStaffRepository staffRepository = new InMemoryStaffRepository();
        InMemoryTeamRepository teamRepository = new InMemoryTeamRepository();
        sottomissioneService = new SottomissioneService(hackathonRepository, teamRepository, staffRepository);

        organizzatore = (Organizzatore) staffRepository.salva(
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi"));
        giudice = (Giudice) staffRepository.salva(
                new Giudice("marco@unicam.it", "password", "Marco Bianchi"));
        mentore = (Mentore) staffRepository.salva(
                new Mentore("sara@unicam.it", "password", "Sara Verdi"));
        mentoreNonAssegnato = (Mentore) staffRepository.salva(
                new Mentore("elena@unicam.it", "password", "Elena Gialli"));

        hackathon = hackathonRepository.salva(new Hackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore, giudice, List.of(mentore)));

        team = teamRepository.salva(new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri")));
        hackathon.iscriviTeam(team);
        hackathon.passaAlProssimoStato();
    }

    @Test
    @DisplayName("organizzatore, giudice e mentore dell'hackathon vedono le sottomissioni")
    void staffAssegnatoVedeLeSottomissioni() {
        sottomissioneService.invia(hackathon.getId(), team.getId(), "Titolo", "Contenuto");

        for (UUID idMembro : List.of(organizzatore.getId(), giudice.getId(), mentore.getId())) {
            List<Sottomissione> sottomissioni =
                    sottomissioneService.trovaPerHackathon(hackathon.getId(), idMembro);
            assertEquals(1, sottomissioni.size());
        }
    }

    @Test
    @DisplayName("senza sottomissioni l'elenco e' vuoto")
    void elencoVuoto() {
        assertTrue(sottomissioneService.trovaPerHackathon(hackathon.getId(), giudice.getId()).isEmpty());
    }

    @Test
    @DisplayName("un membro dello staff non assegnato all'hackathon viene rifiutato")
    void membroNonAssegnato() {
        assertThrows(OperazioneNonAutorizzataException.class,
                () -> sottomissioneService.trovaPerHackathon(hackathon.getId(), mentoreNonAssegnato.getId()));
    }

    @Test
    @DisplayName("un membro dello staff inesistente viene rifiutato")
    void membroInesistente() {
        assertThrows(IllegalArgumentException.class,
                () -> sottomissioneService.trovaPerHackathon(hackathon.getId(), UUID.randomUUID()));
    }
}
