package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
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
 * operazioni riservate all'organizzatore e aggiunta dei mentori.
 */
@DisplayName("Hackathon: organizzatore e mentori")
class HackathonTest {

    private Hackathon hackathon;
    private Organizzatore organizzatore;
    private Mentore mentore;
    private Mentore nuovoMentore;

    @BeforeEach
    void preparaHackathon() {
        organizzatore = new Organizzatore("anna@unicam.it", "password", "Anna Rossi");
        Giudice giudice = new Giudice("marco@unicam.it", "password", "Marco Bianchi");
        mentore = new Mentore("sara@unicam.it", "password", "Sara Verdi");
        nuovoMentore = new Mentore("elena@unicam.it", "password", "Elena Gialli");

        hackathon = new Hackathon(
                "AI Challenge 2026", "Regolamento v1",
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(12),
                "Camerino", new BigDecimal("1000"), 4,
                organizzatore, giudice, List.of(mentore));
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
            assertThrows(IllegalArgumentException.class,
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
            assertThrows(IllegalArgumentException.class,
                    () -> hackathon.aggiungiMentore(UUID.randomUUID(), nuovoMentore));
        }

        @Test
        @DisplayName("l'elenco dei mentori non si modifica dall'esterno")
        void elencoNonModificabile() {
            assertThrows(UnsupportedOperationException.class,
                    () -> hackathon.getMentori().add(nuovoMentore));
        }
    }
}
