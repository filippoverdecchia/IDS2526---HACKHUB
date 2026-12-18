package it.unicam.hackhub.application.invito;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.application.team.TeamService;
import it.unicam.hackhub.domain.invito.Invito;
import it.unicam.hackhub.domain.invito.StatoInvito;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryInvitoRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryTeamRepository;
import it.unicam.hackhub.infrastructure.persistence.memory.InMemoryUtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica i casi d'uso "Invita utente nel team", "Accetta invito nel team"
 * e la regola "un utente appartiene a un solo team".
 *
 * I service sono costruiti a mano con gli adapter in memoria: nessun
 * contesto Spring, quindi i test sono veloci e isolati.
 */
@DisplayName("Inviti nel team")
class InvitoServiceTest {

    private InMemoryTeamRepository teamRepository;
    private InvitoService invitoService;
    private TeamService teamService;

    private Utente luca;
    private Utente giulia;
    private Utente paolo;
    private Team team;

    @BeforeEach
    void prepara() {
        InMemoryUtenteRepository utenteRepository = new InMemoryUtenteRepository();
        teamRepository = new InMemoryTeamRepository();
        InMemoryInvitoRepository invitoRepository = new InMemoryInvitoRepository();

        invitoService = new InvitoService(invitoRepository, teamRepository, utenteRepository);
        teamService = new TeamService(teamRepository, utenteRepository);

        luca = utenteRepository.salva(new Utente("luca@studenti.unicam.it", "password", "Luca Neri"));
        giulia = utenteRepository.salva(new Utente("giulia@studenti.unicam.it", "password", "Giulia Blu"));
        paolo = utenteRepository.salva(new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli"));

        team = teamService.crea("I Byte Perduti", luca.getId());
    }

    @Nested
    @DisplayName("Invita utente nel team")
    class Invita {

        @Test
        @DisplayName("un membro invita un utente senza team: l'invito e' pendente")
        void invitoCreato() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");

            assertEquals(StatoInvito.PENDENTE, invito.getStato());
            assertSame(giulia, invito.getDestinatario());
            assertSame(luca, invito.getMittente());
        }

        @Test
        @DisplayName("chi non e' nel team non puo' invitare")
        void mittenteNonMembro() {
            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> invitoService.invita(team.getId(), paolo.getId(), "giulia@studenti.unicam.it"));
        }

        @Test
        @DisplayName("non si invita un utente che appartiene gia' a un team")
        void destinatarioGiaInUnTeam() {
            teamService.crea("Altro team", paolo.getId());

            assertThrows(IllegalArgumentException.class,
                    () -> invitoService.invita(team.getId(), luca.getId(), "paolo@studenti.unicam.it"));
        }

        @Test
        @DisplayName("non si invita due volte lo stesso utente")
        void invitoDuplicato() {
            invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");

            assertThrows(IllegalArgumentException.class,
                    () -> invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it"));
        }

        @Test
        @DisplayName("un membro non puo' invitare se stesso")
        void autoInvito() {
            assertThrows(IllegalArgumentException.class,
                    () -> invitoService.invita(team.getId(), luca.getId(), "luca@studenti.unicam.it"));
        }

        @Test
        @DisplayName("l'email del destinatario non distingue maiuscole e minuscole")
        void emailSenzaDistinzioneDiMaiuscole() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "Giulia@Studenti.Unicam.it");

            assertSame(giulia, invito.getDestinatario());
        }

        @Test
        @DisplayName("l'email deve appartenere a un utente registrato")
        void emailSconosciuta() {
            assertThrows(IllegalArgumentException.class,
                    () -> invitoService.invita(team.getId(), luca.getId(), "nessuno@studenti.unicam.it"));
        }
    }

    @Nested
    @DisplayName("Accetta invito nel team")
    class Accetta {

        @Test
        @DisplayName("il destinatario accetta ed entra nel team")
        void accettaInvito() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");

            Team aggiornato = invitoService.accetta(invito.getId(), giulia.getId());

            assertTrue(aggiornato.contiene(giulia));
            assertEquals(StatoInvito.ACCETTATO, invito.getStato());
            assertEquals(team.getId(), teamRepository.trovaPerMembro(giulia).orElseThrow().getId());
        }

        @Test
        @DisplayName("un utente che nel frattempo e' entrato in un team non puo' accettare")
        void utenteGiaInUnTeam() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");
            teamService.crea("Team di Giulia", giulia.getId());

            assertThrows(IllegalArgumentException.class,
                    () -> invitoService.accetta(invito.getId(), giulia.getId()));
            assertTrue(invito.isPendente());
        }

        @Test
        @DisplayName("un invito gia' accettato restituisce un errore di stato (409)")
        void invitoGiaAccettato() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");
            invitoService.accetta(invito.getId(), giulia.getId());

            assertThrows(IllegalStateException.class,
                    () -> invitoService.accetta(invito.getId(), giulia.getId()));
        }

        @Test
        @DisplayName("solo il destinatario puo' accettare l'invito")
        void soloIlDestinatarioAccetta() {
            Invito invito = invitoService.invita(team.getId(), luca.getId(), "giulia@studenti.unicam.it");

            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> invitoService.accetta(invito.getId(), paolo.getId()));
            assertTrue(invito.isPendente());
            assertFalse(team.contiene(paolo));
        }
    }

    @Nested
    @DisplayName("Un utente appartiene a un solo team")
    class TeamUnico {

        @Test
        @DisplayName("chi e' gia' in un team non puo' crearne un altro")
        void creatoreGiaInUnTeam() {
            assertThrows(IllegalArgumentException.class,
                    () -> teamService.crea("Secondo team", luca.getId()));
        }
    }
}
