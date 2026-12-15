package it.unicam.hackhub.domain.supporto;

import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.team.Team;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Richiesta di aiuto che un team invia ai mentori dell'hackathon.
 *
 * Nasce APERTA; quando un mentore propone una call passa a CALL_PROPOSTA.
 * E' la richiesta a creare la propria call (Creator) e a controllare che una
 * proposta sia ammessa (Information Expert).
 */
public class RichiestaSupporto {

    private final UUID id;
    private final LocalDateTime data;
    private final String descrizione;
    private final Team team;
    private StatoRichiesta stato;
    private Call call;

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

    /**
     * Controlla, senza cambiare nulla, che si possa proporre una call per la
     * data e l'ora indicate. Il service la chiama prima di prenotare lo slot.
     *
     * @throws IllegalArgumentException se la richiesta ha gia' una call o la data non e' futura
     */
    public void verificaProposta(LocalDateTime dataOra) {
        if (!isAperta()) {
            throw new IllegalArgumentException("La richiesta di supporto ha gia' una call proposta");
        }
        if (dataOra == null || !dataOra.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Data e ora della call devono essere future");
        }
    }

    /** Crea la call prenotata sul Calendar e porta la richiesta in CALL_PROPOSTA. */
    public void proponiCall(Mentore mentore, LocalDateTime dataOra, String link) {
        verificaProposta(dataOra);
        this.call = new Call(dataOra, mentore, link);
        this.stato = StatoRichiesta.CALL_PROPOSTA;
    }

    public UUID getId() { return id; }
    public LocalDateTime getData() { return data; }
    public String getDescrizione() { return descrizione; }
    public Team getTeam() { return team; }
    public StatoRichiesta getStato() { return stato; }

    /** Vuota finche' nessun mentore ha proposto una call. */
    public Optional<Call> getCall() {
        return Optional.ofNullable(call);
    }
}
