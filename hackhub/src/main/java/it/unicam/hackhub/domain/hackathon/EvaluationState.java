package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.team.Team;

/**
 * Fase di valutazione: il giudice esamina le sottomissioni ricevute e, quando
 * sono tutte valutate, l'organizzatore proclama il vincitore.
 *
 * Da questa fase non si avanza con passaAlProssimoStato: l'hackathon si
 * conclude solo con la proclamazione del vincitore, che porta a CONCLUSO.
 */
public class EvaluationState extends AbstractHackathonState {

    public EvaluationState(Hackathon hackathon) {
        super(hackathon);
    }

    @Override
    public void passaAlProssimoStato() {
        throw new IllegalStateException(
                "L'hackathon e' in valutazione: si conclude proclamando il vincitore");
    }

    /**
     * Assegna una valutazione alla sottomissione di un team, verificando che
     * il giudizio provenga dal giudice assegnato a questo hackathon.
     */
    @Override
    public void valutaSottomissione(Team team, Valutazione valutazione) {
        if (team == null || valutazione == null) {
            throw new IllegalArgumentException("Team e valutazione sono obbligatori");
        }
        if (!hackathon.isTeamIscritto(team)) {
            throw new IllegalArgumentException(
                    "Il team " + team.getNome() + " non e' iscritto a questo hackathon");
        }
        if (!valutazione.getAutore().getId().equals(hackathon.getGiudice().getId())) {
            throw new IllegalArgumentException(
                    "Solo il giudice assegnato all'hackathon puo' valutare le sottomissioni");
        }
        hackathon.associaValutazione(team, valutazione);
    }

    /**
     * Il team deve essere iscritto e avere inviato una sottomissione, e tutte
     * le sottomissioni ricevute devono essere gia' state valutate.
     */
    @Override
    public void verificaProclamazione(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Il team vincitore e' obbligatorio");
        }
        if (!hackathon.isTeamIscritto(team)) {
            throw new IllegalArgumentException(
                    "Il team " + team.getNome() + " non e' iscritto a questo hackathon");
        }
        if (hackathon.sottomissioneDi(team).isEmpty()) {
            throw new IllegalArgumentException(
                    "Il team " + team.getNome() + " non ha inviato alcuna sottomissione");
        }
        boolean tutteValutate = hackathon.getSottomissioni().stream()
                .allMatch(Sottomissione::isValutata);
        if (!tutteValutate) {
            throw new IllegalStateException(
                    "Non e' possibile proclamare il vincitore: ci sono sottomissioni non ancora valutate");
        }
    }

    /** Registra il vincitore e porta l'hackathon nella fase conclusa. */
    @Override
    public void proclamaVincitore(Team team) {
        hackathon.associaVincitore(team);
        hackathon.cambiaStato(HackathonStateFactory.crea(HackathonStateType.CONCLUSO, hackathon));
    }

    /** Una violazione puo' emergere anche esaminando le sottomissioni. */
    @Override
    public void aggiungiSegnalazione(Segnalazione segnalazione) {
        registraSegnalazione(segnalazione);
    }

    @Override
    public HackathonStateType tipo() {
        return HackathonStateType.IN_VALUTAZIONE;
    }
}
