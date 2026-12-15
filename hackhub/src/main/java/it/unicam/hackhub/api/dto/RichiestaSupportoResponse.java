package it.unicam.hackhub.api.dto;

import it.unicam.hackhub.domain.supporto.Call;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Dati di una richiesta di supporto esposti al client. I campi della call
 * sono null finche' nessun mentore ne ha proposta una.
 */
public record RichiestaSupportoResponse(
        UUID id,
        UUID idTeam,
        String team,
        String descrizione,
        LocalDateTime data,
        String stato,
        LocalDateTime dataOraCall,
        String mentoreCall,
        String linkCall
) {

    public static RichiestaSupportoResponse da(RichiestaSupporto richiesta) {
        return new RichiestaSupportoResponse(
                richiesta.getId(),
                richiesta.getTeam().getId(),
                richiesta.getTeam().getNome(),
                richiesta.getDescrizione(),
                richiesta.getData(),
                richiesta.getStato().name(),
                richiesta.getCall().map(Call::getDataOra).orElse(null),
                richiesta.getCall().map(call -> call.getMentore().getNome()).orElse(null),
                richiesta.getCall().map(Call::getLink).orElse(null));
    }
}
