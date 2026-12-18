package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import it.unicam.hackhub.domain.team.Team;

/**
 * Base comune degli stati concreti.
 *
 * Due scelte progettuali:
 *
 * 1) tiene un riferimento al Context (l'Hackathon), cosi' ogni stato puo'
 *    consultare date, scadenze e team iscritti senza riceverli come parametro;
 *
 * 2) OGNI OPERAZIONE E' VIETATA PER DEFAULT: uno stato concreto fa override
 *    solo di cio' che consente. Lo stato finale non fa alcun override e
 *    blocca tutto senza una riga di codice in piu'.
 *    Unica eccezione: aggiungiMentore e' consentita in quasi tutte le fasi,
 *    quindi qui la si permette e lo stato finale la vieta.
 *
 * Il divieto e' segnalato con IllegalStateException perche' i dati passati
 * sono corretti: e' l'hackathon a trovarsi nella fase sbagliata. Il gestore
 * degli errori la tradurra' in una risposta 409 Conflict.
 */
public abstract class AbstractHackathonState implements HackathonState {

    protected final Hackathon hackathon;

    protected AbstractHackathonState(Hackathon hackathon) {
        this.hackathon = hackathon;
    }

    @Override
    public void passaAlProssimoStato() {
        throw operazioneNonPermessa("avanzare di fase");
    }

    @Override
    public void iscriviTeam(Team team) {
        throw operazioneNonPermessa("iscrivere un team");
    }

    @Override
    public void aggiungiSottomissione(Team team, Sottomissione sottomissione) {
        throw operazioneNonPermessa("inviare una sottomissione");
    }

    @Override
    public void valutaSottomissione(Team team, Valutazione valutazione) {
        throw operazioneNonPermessa("valutare una sottomissione");
    }

    @Override
    public void verificaProclamazione(Team team) {
        throw operazioneNonPermessa("proclamare il vincitore");
    }

    @Override
    public void proclamaVincitore(Team team) {
        throw operazioneNonPermessa("proclamare il vincitore");
    }

    @Override
    public void aggiungiRichiestaSupporto(RichiestaSupporto richiesta) {
        throw operazioneNonPermessa("richiedere supporto");
    }

    @Override
    public void verificaPropostaCall() {
        throw operazioneNonPermessa("proporre una call");
    }

    @Override
    public void aggiungiSegnalazione(Segnalazione segnalazione) {
        throw operazioneNonPermessa("inviare una segnalazione");
    }

    /**
     * Comportamento comune agli stati che accettano segnalazioni: il team
     * segnalato deve essere iscritto all'hackathon.
     */
    protected void registraSegnalazione(Segnalazione segnalazione) {
        if (segnalazione == null) {
            throw new IllegalArgumentException("La segnalazione e' obbligatoria");
        }
        verificaTeamIscritto(segnalazione.getTeam());
        hackathon.associaSegnalazione(segnalazione);
    }

    /** Consentita per default: solo EndedState la vieta. */
    @Override
    public void aggiungiMentore(Mentore mentore) {
        hackathon.associaMentore(mentore);
    }

    /**
     * Controllo comune alle operazioni che riguardano un team: il team deve
     * essere iscritto all'hackathon. Scritto una sola volta e usato da tutti
     * gli stati che lavorano sui team iscritti.
     */
    protected void verificaTeamIscritto(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Il team e' obbligatorio");
        }
        if (!hackathon.isTeamIscritto(team)) {
            throw new IllegalArgumentException(
                    "Il team " + team.getNome() + " non e' iscritto a questo hackathon");
        }
    }

    /** Messaggio uniforme per tutte le operazioni vietate nella fase corrente. */
    protected IllegalStateException operazioneNonPermessa(String operazione) {
        return new IllegalStateException(
                "Non e' possibile " + operazione
                        + ": l'hackathon si trova nella fase " + tipo());
    }
}
