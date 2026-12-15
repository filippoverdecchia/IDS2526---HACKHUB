package it.unicam.hackhub.api.controller;

import it.unicam.hackhub.api.dto.ProponiCallRequest;
import it.unicam.hackhub.api.dto.RichiediSupportoRequest;
import it.unicam.hackhub.api.dto.RichiestaSupportoResponse;
import it.unicam.hackhub.application.supporto.SupportoService;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Punto di ingresso REST per le richieste di supporto dei team ai mentori.
 * Gli endpoint sono annidati sotto l'hackathon a cui la richiesta si riferisce.
 */
@RestController
@RequestMapping("/api/hackathons/{idHackathon}/richieste-supporto")
public class SupportoController {

    private final SupportoService supportoService;

    public SupportoController(SupportoService supportoService) {
        this.supportoService = supportoService;
    }

    /** Caso d'uso "Richiedi supporto". */
    @PostMapping
    public ResponseEntity<RichiestaSupportoResponse> richiediSupporto(
            @PathVariable UUID idHackathon,
            @Valid @RequestBody RichiediSupportoRequest richiesta) {

        RichiestaSupporto registrata = supportoService.richiedi(
                idHackathon, richiesta.idUtente(), richiesta.descrizione());
        return ResponseEntity.status(HttpStatus.CREATED).body(RichiestaSupportoResponse.da(registrata));
    }

    /** Caso d'uso "Proponi una call": la prenotazione passa per il Calendar esterno. */
    @PostMapping("/{idRichiesta}/call")
    public RichiestaSupportoResponse proponiCall(@PathVariable UUID idHackathon,
                                                 @PathVariable UUID idRichiesta,
                                                 @Valid @RequestBody ProponiCallRequest richiesta) {
        return RichiestaSupportoResponse.da(supportoService.proponiCall(
                idHackathon, idRichiesta, richiesta.idMentore(), richiesta.dataOra()));
    }

    /**
     * Caso d'uso "Visualizza richieste di supporto".
     * Il mentore si identifica con il parametro idMentore, perche' la
     * piattaforma non gestisce sessioni (vedi il caso d'uso "Accedi").
     */
    @GetMapping
    public List<RichiestaSupportoResponse> elencoRichieste(@PathVariable UUID idHackathon,
                                                           @RequestParam UUID idMentore) {
        return supportoService.trovaRichieste(idHackathon, idMentore).stream()
                .map(RichiestaSupportoResponse::da)
                .toList();
    }
}
