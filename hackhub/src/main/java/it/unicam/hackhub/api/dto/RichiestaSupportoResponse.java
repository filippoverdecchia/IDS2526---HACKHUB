package it.unicam.hackhub.api.dto;

import it.unicam.hackhub.domain.supporto.RichiestaSupporto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Dati di una richiesta di supporto esposti al client. */
public record RichiestaSupportoResponse(
        UUID id,
        UUID idTeam,
        String team,
        String descrizione,
        LocalDateTime data,
        String stato
) {

    public static RichiestaSupportoResponse da(RichiestaSupporto richiesta) {
        return new RichiestaSupportoResponse(
                richiesta.getId(),
                richiesta.getTeam().getId(),
                richiesta.getTeam().getNome(),
                richiesta.getDescrizione(),
                richiesta.getData(),
                richiesta.getStato().name());
    }
}
