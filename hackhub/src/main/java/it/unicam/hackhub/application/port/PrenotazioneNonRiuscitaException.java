package it.unicam.hackhub.application.port;

/**
 * Il Calendar esterno non ha prenotato lo slot della call.
 *
 * Come per il pagamento, e' un servizio esterno che ha fallito: il gestore
 * degli errori la traduce in 502 Bad Gateway.
 */
public class PrenotazioneNonRiuscitaException extends RuntimeException {

    public PrenotazioneNonRiuscitaException(String messaggio) {
        super(messaggio);
    }
}
