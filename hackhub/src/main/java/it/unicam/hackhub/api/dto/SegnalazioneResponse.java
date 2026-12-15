package it.unicam.hackhub.api.dto;

import it.unicam.hackhub.domain.segnalazione.Segnalazione;

import java.time.LocalDateTime;
import java.util.UUID;

/** Dati di una segnalazione esposti all'organizzatore. */
public record SegnalazioneResponse(
        UUID id,
        UUID idTeam,
        String team,
        UUID idMentore,
        String mentore,
        String motivazione,
        LocalDateTime data
) {

    public static SegnalazioneResponse da(Segnalazione segnalazione) {
        return new SegnalazioneResponse(
                segnalazione.getId(),
                segnalazione.getTeam().getId(),
                segnalazione.getTeam().getNome(),
                segnalazione.getMentore().getId(),
                segnalazione.getMentore().getNome(),
                segnalazione.getMotivazione(),
                segnalazione.getData());
    }
}
