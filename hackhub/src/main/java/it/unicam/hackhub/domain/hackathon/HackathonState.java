package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import it.unicam.hackhub.domain.team.Team;

/**
 * Ruolo "State" del pattern State (GoF).
 *
 * Ogni stato concreto incapsula CIO' CHE E' PERMESSO nella sua fase: grazie a
 * questa interfaccia, nel resto del progetto non serve nessun if o switch
 * sulla fase dell'hackathon.
 *
 * Corrispondenza tra fase e operazione consentita:
 *   IN_ISCRIZIONE  -> iscriviTeam
 *   IN_CORSO       -> aggiungiSottomissione, aggiungiRichiestaSupporto, verificaPropostaCall,
 *                     aggiungiSegnalazione
 *   IN_VALUTAZIONE -> valutaSottomissione, verificaProclamazione, proclamaVincitore,
 *                     aggiungiSegnalazione
 *   CONCLUSO       -> nessuna
 *
 * Fa eccezione aggiungiMentore, consentita in tutte le fasi tranne CONCLUSO.
 */
public interface HackathonState {

    /** Porta l'hackathon alla fase successiva, se consentito. */
    void passaAlProssimoStato();

    /** Iscrive un team all'hackathon. Consentito solo in fase di iscrizione. */
    void iscriviTeam(Team team);

    /** Registra la sottomissione di un team. Consentito solo a hackathon in corso. */
    void aggiungiSottomissione(Team team, Sottomissione sottomissione);

    /** Assegna una valutazione alla sottomissione di un team. Consentito solo in valutazione. */
    void valutaSottomissione(Team team, Valutazione valutazione);

    /** Aggiunge un mentore all'hackathon. Consentito finche' l'hackathon non e' concluso. */
    void aggiungiMentore(Mentore mentore);

    /**
     * Verifica che il team possa essere proclamato vincitore, senza cambiare
     * nulla. Consentito solo in valutazione.
     */
    void verificaProclamazione(Team team);

    /** Registra il vincitore e conclude l'hackathon. Consentito solo in valutazione. */
    void proclamaVincitore(Team team);

    /** Registra una richiesta di supporto di un team. Consentito solo a hackathon in corso. */
    void aggiungiRichiestaSupporto(RichiestaSupporto richiesta);

    /** Controlla che si possa proporre una call. Consentito solo a hackathon in corso. */
    void verificaPropostaCall();

    /** Registra la segnalazione di un mentore. Consentito in corso e in valutazione. */
    void aggiungiSegnalazione(Segnalazione segnalazione);

    /** Tipo enumerato corrispondente a questo stato. */
    HackathonStateType tipo();
}
