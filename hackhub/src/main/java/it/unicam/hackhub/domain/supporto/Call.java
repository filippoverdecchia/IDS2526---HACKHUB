package it.unicam.hackhub.domain.supporto;

import it.unicam.hackhub.domain.staff.Mentore;

import java.time.LocalDateTime;
import java.util.UUID;

/** Call proposta da un mentore in risposta a una richiesta di supporto. */
public class Call {

    private final UUID id;
    private final LocalDateTime dataOra;
    private final Mentore mentore;
    private final String link;

    /**
     * Creata dalla richiesta di supporto a cui risponde (Creator), dopo che
     * il Calendar ha prenotato lo slot e restituito il link.
     */
    Call(LocalDateTime dataOra, Mentore mentore, String link) {
        if (dataOra == null || mentore == null || link == null || link.isBlank()) {
            throw new IllegalArgumentException("Data, mentore e link della call sono obbligatori");
        }
        this.id = UUID.randomUUID();
        this.dataOra = dataOra;
        this.mentore = mentore;
        this.link = link;
    }

    public UUID getId() { return id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public Mentore getMentore() { return mentore; }
    public String getLink() { return link; }
}
