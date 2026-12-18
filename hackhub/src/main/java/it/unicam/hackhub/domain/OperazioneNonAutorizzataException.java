package it.unicam.hackhub.domain;

/**
 * Chi chiede l'operazione non ha il permesso di eseguirla sulla risorsa
 * indicata: per esempio non e' l'organizzatore di quell'hackathon, non e'
 * fra i suoi mentori o non e' il destinatario dell'invito.
 *
 * E' diversa da IllegalArgumentException (dati sbagliati, 400) e da
 * IllegalStateException (fase sbagliata, 409): il gestore degli errori la
 * traduce in 403 Forbidden.
 */
public class OperazioneNonAutorizzataException extends RuntimeException {

    public OperazioneNonAutorizzataException(String messaggio) {
        super(messaggio);
    }
}
