package it.unicam.hackhub.application.port;

/**
 * Il sistema di pagamento esterno non ha eseguito il pagamento.
 *
 * Non e' ne' un dato sbagliato ne' una fase sbagliata dell'hackathon: e' un
 * servizio esterno che ha fallito. Per questo ha un'eccezione propria, che
 * il gestore degli errori traduce in 502 Bad Gateway.
 */
public class PagamentoNonRiuscitoException extends RuntimeException {

    public PagamentoNonRiuscitoException(String messaggio) {
        super(messaggio);
    }
}
