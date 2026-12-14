package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.staff.Mentore;

/**
 * Fase finale: nessuna operazione consentita.
 *
 * Eredita da AbstractHackathonState il divieto su tutte le operazioni,
 * incluso l'avanzamento di fase. L'unico override serve a vietare anche
 * l'aggiunta di un mentore, che le altre fasi consentono.
 */
public class EndedState extends AbstractHackathonState {

    public EndedState(Hackathon hackathon) {
        super(hackathon);
    }

    @Override
    public void aggiungiMentore(Mentore mentore) {
        throw operazioneNonPermessa("aggiungere un mentore");
    }

    @Override
    public HackathonStateType tipo() {
        return HackathonStateType.CONCLUSO;
    }
}
