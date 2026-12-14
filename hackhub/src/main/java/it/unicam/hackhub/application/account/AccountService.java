package it.unicam.hackhub.application.account;

import it.unicam.hackhub.application.port.StaffRepository;
import it.unicam.hackhub.application.port.UtenteRepository;
import it.unicam.hackhub.domain.staff.Account;
import it.unicam.hackhub.domain.staff.Utente;

/**
 * Logica dei casi d'uso "Registrati" e "Accedi".
 *
 * La registrazione crea solo account di tipo Utente: i membri dello staff
 * non si registrano dalla piattaforma.
 *
 * L'accesso e' volutamente semplificato: verifica email e password e
 * restituisce l'account trovato, senza token ne' sessione. Il client usa poi
 * l'identificativo ricevuto nelle richieste successive.
 */
public class AccountService {

    private static final String CREDENZIALI_NON_VALIDE = "Credenziali non valide";

    private final UtenteRepository utenteRepository;
    private final StaffRepository staffRepository;

    public AccountService(UtenteRepository utenteRepository, StaffRepository staffRepository) {
        this.utenteRepository = utenteRepository;
        this.staffRepository = staffRepository;
    }

    /**
     * Registra un nuovo utente.
     *
     * @throws IllegalArgumentException se i dati mancano o l'email e' gia' registrata
     */
    public Utente registra(String nome, String email, String password) {
        if (nome == null || nome.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Nome, email e password sono obbligatori");
        }
        if (utenteRepository.trovaPerEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email gia' registrata: " + email);
        }

        Utente utente = new Utente(email, password, nome);
        return utenteRepository.salva(utente);
    }

    /**
     * Verifica le credenziali e restituisce l'account corrispondente.
     * L'email e' cercata prima fra gli utenti e poi fra i membri dello staff.
     *
     * Email sconosciuta e password errata producono lo stesso messaggio, cosi'
     * dalla risposta non si capisce quali email sono registrate.
     *
     * @throws IllegalArgumentException se le credenziali non sono valide
     */
    public Account accedi(String email, String password) {
        Account account = utenteRepository.trovaPerEmail(email)
                .<Account>map(utente -> utente)
                .or(() -> staffRepository.trovaPerEmail(email))
                .orElseThrow(() -> new IllegalArgumentException(CREDENZIALI_NON_VALIDE));

        if (!account.verificaPassword(password)) {
            throw new IllegalArgumentException(CREDENZIALI_NON_VALIDE);
        }
        return account;
    }
}
