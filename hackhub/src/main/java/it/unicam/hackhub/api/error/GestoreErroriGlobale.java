package it.unicam.hackhub.api.error;

import it.unicam.hackhub.application.port.PagamentoNonRiuscitoException;
import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.application.port.PrenotazioneNonRiuscitaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Traduce le eccezioni del dominio in risposte HTTP.
 *
 * Centralizzare qui la traduzione mantiene i controller privi di blocchi
 * try/catch e garantisce che lo stesso tipo di errore produca sempre la
 * stessa risposta (Pure Fabrication: una classe che non rappresenta un
 * concetto del dominio ma raccoglie una responsabilita' tecnica).
 *
 * Corrispondenza fra eccezioni e codici:
 *   IllegalArgumentException -> 400, i dati forniti non sono validi
 *   IllegalStateException    -> 409, l'operazione non e' ammessa nella fase corrente
 *   OperazioneNonAutorizzataException -> 403, chi chiede non ha il permesso sulla risorsa
 *   PagamentoNonRiuscitoException -> 502, il sistema di pagamento esterno ha fallito
 *   PrenotazioneNonRiuscitaException -> 502, il Calendar esterno non ha prenotato la call
 *   errori di formato della richiesta (validazione, JSON, parametri) -> 400
 */
@RestControllerAdvice
public class GestoreErroriGlobale {

    /** Dati non validi o entita' non trovata. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> datiNonValidi(IllegalArgumentException eccezione) {
        return risposta(HttpStatus.BAD_REQUEST, eccezione.getMessage());
    }

    /** Operazione richiesta in una fase che non la consente. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> operazioneNonAmmessa(IllegalStateException eccezione) {
        return risposta(HttpStatus.CONFLICT, eccezione.getMessage());
    }

    /** Chi chiede non ha il permesso di eseguire l'operazione. */
    @ExceptionHandler(OperazioneNonAutorizzataException.class)
    public ResponseEntity<Map<String, Object>> nonAutorizzata(OperazioneNonAutorizzataException eccezione) {
        return risposta(HttpStatus.FORBIDDEN, eccezione.getMessage());
    }

    /** Il sistema di pagamento esterno non ha eseguito il pagamento. */
    @ExceptionHandler(PagamentoNonRiuscitoException.class)
    public ResponseEntity<Map<String, Object>> pagamentoNonRiuscito(PagamentoNonRiuscitoException eccezione) {
        return risposta(HttpStatus.BAD_GATEWAY, eccezione.getMessage());
    }

    /** Il Calendar esterno non ha prenotato la call. */
    @ExceptionHandler(PrenotazioneNonRiuscitaException.class)
    public ResponseEntity<Map<String, Object>> prenotazioneNonRiuscita(PrenotazioneNonRiuscitaException eccezione) {
        return risposta(HttpStatus.BAD_GATEWAY, eccezione.getMessage());
    }

    /** Violazione dei vincoli di formato dichiarati sui DTO di richiesta. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> formatoNonValido(MethodArgumentNotValidException eccezione) {
        String dettaglio = eccezione.getBindingResult().getFieldErrors().stream()
                .map(errore -> errore.getField() + ": " + errore.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return risposta(HttpStatus.BAD_REQUEST,
                dettaglio.isEmpty() ? "richiesta non valida" : dettaglio);
    }

    /** Corpo della richiesta non leggibile: JSON malformato o valore di tipo sbagliato. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> corpoNonLeggibile(HttpMessageNotReadableException eccezione) {
        return risposta(HttpStatus.BAD_REQUEST,
                "Il corpo della richiesta non e' leggibile: controlla il formato JSON e i valori");
    }

    /** Parametro del percorso di tipo sbagliato, ad esempio un UUID malformato. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametroNonValido(MethodArgumentTypeMismatchException eccezione) {
        return risposta(HttpStatus.BAD_REQUEST,
                "Valore non valido per il parametro '" + eccezione.getName() + "'");
    }

    private ResponseEntity<Map<String, Object>> risposta(HttpStatus stato, String messaggio) {
        return ResponseEntity.status(stato).body(Map.of(
                "istante", LocalDateTime.now().toString(),
                "stato", stato.value(),
                "errore", stato.getReasonPhrase(),
                "messaggio", Objects.requireNonNullElse(messaggio, stato.getReasonPhrase())));
    }
}
