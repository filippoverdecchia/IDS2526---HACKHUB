package it.unicam.hackhub.domain.invito;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica le regole dell'invito, sul solo dominio.
 */
@DisplayName("Invito nel team")
class InvitoTest {

    private Utente mittente;
    private Utente destinatario;
    private Team team;
    private Invito invito;

    @BeforeEach
    void preparaInvito() {
        mittente = new Utente("luca@studenti.unicam.it", "password", "Luca Neri");
        destinatario = new Utente("giulia@studenti.unicam.it", "password", "Giulia Blu");
        team = new Team("I Byte Perduti", mittente);
        invito = new Invito(team, mittente, destinatario);
    }

    @Test
    @DisplayName("un nuovo invito e' pendente")
    void nuovoInvitoPendente() {
        assertTrue(invito.isPendente());
        assertEquals(StatoInvito.PENDENTE, invito.getStato());
    }

    @Test
    @DisplayName("accettando, il destinatario entra nel team e l'invito diventa ACCETTATO")
    void accettaAggiungeIlDestinatario() {
        Team risultato = invito.accetta(destinatario);

        assertSame(team, risultato);
        assertTrue(team.contiene(destinatario));
        assertEquals(2, team.numeroMembri());
        assertEquals(StatoInvito.ACCETTATO, invito.getStato());
        assertFalse(invito.isPendente());
    }

    @Test
    @DisplayName("solo il destinatario puo' accettare")
    void soloIlDestinatarioAccetta() {
        Utente estraneo = new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli");

        assertThrows(OperazioneNonAutorizzataException.class, () -> invito.accetta(estraneo));
        assertTrue(invito.isPendente());
        assertFalse(team.contiene(estraneo));
    }

    @Test
    @DisplayName("un invito gia' accettato non si puo' accettare di nuovo")
    void invitoNonPiuPendente() {
        invito.accetta(destinatario);

        assertThrows(IllegalStateException.class, () -> invito.accetta(destinatario));
    }
}
