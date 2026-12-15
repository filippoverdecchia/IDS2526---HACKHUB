package it.unicam.hackhub.domain.supporto;

/** Fasi di una richiesta di supporto. */
public enum StatoRichiesta {
    /** Inviata dal team, nessun mentore ha ancora proposto una call. */
    APERTA,
    /** Un mentore ha proposto una call prenotata sul Calendar. */
    CALL_PROPOSTA
}
