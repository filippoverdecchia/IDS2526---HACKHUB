package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica le regole dell'hackathon introdotte nell'iterazione 3:
 * operazioni riservate all'organizzatore, aggiunta dei mentori e
 * proclamazione del vincitore.
 */
@DisplayName("Hackathon: organizzatore, mentori e vincitore")
class HackathonTest {

    private Hackathon hackathon;
    private Organizzatore organizzatore;
    private Mentore mentore;
    private Mentore nuovoMentore;
    private Giudice giudice;
    private Team team;
    private Team altroTeam;

    @BeforeEach
    void preparaHackathon() {
        organizzatore = new Organizzatore("anna@unicam.it", "password", "Anna Rossi");
        giudice = new Giudice("marco@unicam.it", "password", "Marco Bianchi");
        mentore = new Mentore("sara@unicam.it", "password", "Sara Verdi");
        nuovoMentore = new Mentore("elena@unicam.it", "password", "Elena Gialli");

        hackathon = new Hackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore, giudice, List.of(mentore));

        team = new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri"));
        altroTeam = new Team("Null Pointer",
                new Utente("giulia@studenti.unicam.it", "password", "Giulia Blu"));
    }

    @Nested
    @DisplayName("Verifica dell'organizzatore")
    class VerificaOrganizzatore {

        @Test
        @DisplayName("l'organizzatore dell'hackathon supera la verifica")
        void organizzatoreCorretto() {
            assertDoesNotThrow(() -> hackathon.verificaOrganizzatore(organizzatore.getId()));
        }

        @Test
        @DisplayName("chi non e' l'organizzatore viene rifiutato")
        void altroAccount() {
            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> hackathon.verificaOrganizzatore(UUID.randomUUID()));
        }
    }

    @Nested
    @DisplayName("Aggiungi mentore")
    class AggiungiMentore {

        @Test
        @DisplayName("l'organizzatore aggiunge un mentore durante le iscrizioni")
        void aggiuntaInIscrizione() {
            hackathon.aggiungiMentore(organizzatore.getId(), nuovoMentore);

            assertEquals(2, hackathon.getMentori().size());
        }

        @Test
        @DisplayName("l'aggiunta e' consentita anche a hackathon in corso")
        void aggiuntaInCorso() {
            hackathon.passaAlProssimoStato();

            hackathon.aggiungiMentore(organizzatore.getId(), nuovoMentore);

            assertEquals(2, hackathon.getMentori().size());
        }

        @Test
        @DisplayName("un mentore gia' assegnato e' rifiutato")
        void mentoreGiaAssegnato() {
            assertThrows(IllegalArgumentException.class,
                    () -> hackathon.aggiungiMentore(organizzatore.getId(), mentore));
        }

        @Test
        @DisplayName("chi non e' l'organizzatore non puo' aggiungere mentori")
        void nonOrganizzatore() {
            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> hackathon.aggiungiMentore(UUID.randomUUID(), nuovoMentore));
        }

        @Test
        @DisplayName("l'elenco dei mentori non si modifica dall'esterno")
        void elencoNonModificabile() {
            assertThrows(UnsupportedOperationException.class,
                    () -> hackathon.getMentori().add(nuovoMentore));
        }

        @Test
        @DisplayName("a hackathon concluso non si possono aggiungere mentori")
        void aggiuntaRifiutataAdHackathonConcluso() {
            portaInValutazioneConSottomissioni();
            hackathon.valutaSottomissione(team, unaValutazione());
            hackathon.valutaSottomissione(altroTeam, unaValutazione());
            hackathon.proclamaVincitore(team);

            assertThrows(IllegalStateException.class,
                    () -> hackathon.aggiungiMentore(organizzatore.getId(), nuovoMentore));
        }
    }

    @Nested
    @DisplayName("Proclama vincitore")
    class ProclamaVincitore {

        @Test
        @DisplayName("con tutte le sottomissioni valutate il vincitore e' proclamato e l'hackathon si conclude")
        void proclamazioneRiuscita() {
            portaInValutazioneConSottomissioni();
            hackathon.valutaSottomissione(team, unaValutazione());
            hackathon.valutaSottomissione(altroTeam, unaValutazione());

            hackathon.verificaProclamazione(organizzatore.getId(), team);
            hackathon.proclamaVincitore(team);

            assertEquals(HackathonStateType.CONCLUSO, hackathon.tipoStato());
            assertEquals(team, hackathon.getVincitore().orElseThrow());
        }

        @Test
        @DisplayName("con una sottomissione non ancora valutata la proclamazione e' rifiutata")
        void sottomissioneNonValutata() {
            portaInValutazioneConSottomissioni();
            hackathon.valutaSottomissione(team, unaValutazione());

            assertThrows(IllegalStateException.class,
                    () -> hackathon.verificaProclamazione(organizzatore.getId(), team));
        }

        @Test
        @DisplayName("fuori dalla fase di valutazione la proclamazione e' rifiutata")
        void faseSbagliata() {
            hackathon.iscriviTeam(team);

            assertAll(
                    () -> assertThrows(IllegalStateException.class,
                            () -> hackathon.verificaProclamazione(organizzatore.getId(), team)),
                    () -> assertThrows(IllegalStateException.class,
                            () -> hackathon.proclamaVincitore(team)));
        }

        @Test
        @DisplayName("un team non iscritto non puo' essere proclamato vincitore")
        void teamNonIscritto() {
            portaInValutazioneConSottomissioni();
            Team estraneo = new Team("Estranei",
                    new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli"));

            assertThrows(IllegalArgumentException.class,
                    () -> hackathon.verificaProclamazione(organizzatore.getId(), estraneo));
        }

        @Test
        @DisplayName("un giudice diverso da quello dell'hackathon non puo' valutare")
        void giudiceNonAssegnato() {
            portaInValutazioneConSottomissioni();
            Giudice altroGiudice = new Giudice("piero@unicam.it", "password", "Piero Neri");

            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> hackathon.valutaSottomissione(team, new Valutazione("Ok", 7, altroGiudice)));
        }

        @Test
        @DisplayName("solo l'organizzatore puo' proclamare il vincitore")
        void nonOrganizzatore() {
            portaInValutazioneConSottomissioni();

            assertThrows(OperazioneNonAutorizzataException.class,
                    () -> hackathon.verificaProclamazione(giudice.getId(), team));
        }
    }

    // ===== metodi di supporto =====

    /** Iscrive due team, fa inviare a entrambi una sottomissione e porta l'hackathon in valutazione. */
    private void portaInValutazioneConSottomissioni() {
        hackathon.iscriviTeam(team);
        hackathon.iscriviTeam(altroTeam);
        hackathon.passaAlProssimoStato();
        hackathon.aggiungiSottomissione(team, new Sottomissione("Titolo", "Contenuto"));
        hackathon.aggiungiSottomissione(altroTeam, new Sottomissione("Altro titolo", "Altro contenuto"));
        hackathon.passaAlProssimoStato();
    }

    private Valutazione unaValutazione() {
        return new Valutazione("Buon lavoro", 8, giudice);
    }
}
