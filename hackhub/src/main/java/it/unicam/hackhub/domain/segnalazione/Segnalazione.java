package it.unicam.hackhub.domain.segnalazione;

import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Segnalazione con cui un mentore avvisa l'organizzatore di una possibile
 * violazione del regolamento da parte di un team.
 */
public class Segnalazione {

    private final UUID id;
    private final LocalDateTime data;
    private final Team team;
    private final Mentore mentore;
    private final String motivazione;

    /**
     * @throws IllegalArgumentException se team o mentore mancano o la motivazione e' vuota
     */
    public Segnalazione(Team team, Mentore mentore, String motivazione) {
        if (team == null || mentore == null) {
            throw new IllegalArgumentException("Team e mentore della segnalazione sono obbligatori");
        }
        if (motivazione == null || motivazione.isBlank()) {
            throw new IllegalArgumentException("La motivazione della segnalazione e' obbligatoria");
        }
        this.id = UUID.randomUUID();
        this.data = LocalDateTime.now();
        this.team = team;
        this.mentore = mentore;
        this.motivazione = motivazione;
    }

    public UUID getId() { return id; }
    public LocalDateTime getData() { return data; }
    public Team getTeam() { return team; }
    public Mentore getMentore() { return mentore; }
    public String getMotivazione() { return motivazione; }
}
