package it.unicam.hackhub.api.controller;

import it.unicam.hackhub.api.dto.SegnalaViolazioneRequest;
import it.unicam.hackhub.api.dto.SegnalazioneResponse;
import it.unicam.hackhub.application.segnalazione.SegnalazioneService;
import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Punto di ingresso REST per le segnalazioni di violazione del regolamento. */
@RestController
@RequestMapping("/api/hackathons/{idHackathon}/segnalazioni")
public class SegnalazioneController {

    private final SegnalazioneService segnalazioneService;

    public SegnalazioneController(SegnalazioneService segnalazioneService) {
        this.segnalazioneService = segnalazioneService;
    }

    /** Caso d'uso "Segnala violazione regolamento". */
    @PostMapping
    public ResponseEntity<SegnalazioneResponse> segnalaViolazione(
            @PathVariable UUID idHackathon,
            @Valid @RequestBody SegnalaViolazioneRequest richiesta) {

        Segnalazione segnalazione = segnalazioneService.segnala(
                idHackathon, richiesta.idMentore(), richiesta.idTeam(), richiesta.motivazione());
        return ResponseEntity.status(HttpStatus.CREATED).body(SegnalazioneResponse.da(segnalazione));
    }

    /**
     * Caso d'uso "Visualizza segnalazioni".
     * L'organizzatore si identifica con il parametro idOrganizzatore, perche'
     * la piattaforma non gestisce sessioni (vedi il caso d'uso "Accedi").
     */
    @GetMapping
    public List<SegnalazioneResponse> elencoSegnalazioni(@PathVariable UUID idHackathon,
                                                         @RequestParam UUID idOrganizzatore) {
        return segnalazioneService.trovaSegnalazioni(idHackathon, idOrganizzatore).stream()
                .map(SegnalazioneResponse::da)
                .toList();
    }
}
