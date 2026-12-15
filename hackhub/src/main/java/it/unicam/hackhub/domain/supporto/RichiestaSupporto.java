package it.unicam.hackhub.domain.supporto;

import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Richiesta di aiuto che un team invia ai mentori dell'hackathon.
 *
 * Nasce APERTA; quando un mentore propone una call passa a CALL_PROPOSTA.
 */
public class RichiestaSupporto {

    private final UUID id;
    private final LocalDateTime data;
    private final String descrizione;
    private final Team team;
    private StatoRichiesta stato;

    /**
     * @throws IllegalArgumentException se il team manca o la descrizione e' vuota
     */
    public RichiestaSupporto(Team team, String descrizione) {
        if (team == null) {
            throw new IllegalArgumentException("Il team della richiesta e' obbligatorio");
        }
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione della richiesta e' obbligatoria");
        }
        this.id = UUID.randomUUID();
        this.data = LocalDateTime.now();
        this.descrizione = descrizione;
        this.team = team;
        this.stato = StatoRichiesta.APERTA;
    }

    public boolean isAperta() {
        return stato == StatoRichiesta.APERTA;
    }

    public UUID getId() { return id; }
    public LocalDateTime getData() { return data; }
    public String getDescrizione() { return descrizione; }
    public Team getTeam() { return team; }
    public StatoRichiesta getStato() { return stato; }
}
