package it.unicam.hackhub.infrastructure.config;

import it.unicam.hackhub.application.port.StaffRepository;
import it.unicam.hackhub.application.port.UtenteRepository;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.Utente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Popola la persistenza in memoria con alcuni account all'avvio e ne scrive
 * gli identificativi nel log.
 *
 * Serve a poter provare subito gli endpoint. Gli utenti possono anche
 * registrarsi da soli, ma i membri dello staff no: la registrazione e'
 * riservata ai visitatori, quindi senza questi dati non esisterebbe alcun
 * organizzatore da indicare nella creazione di un hackathon.
 */
@Component
public class DatiDiEsempio implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatiDiEsempio.class);

    private final StaffRepository staffRepository;
    private final UtenteRepository utenteRepository;

    public DatiDiEsempio(StaffRepository staffRepository, UtenteRepository utenteRepository) {
        this.staffRepository = staffRepository;
        this.utenteRepository = utenteRepository;
    }

    @Override
    public void run(String... args) {
        Organizzatore organizzatore =
                new Organizzatore("anna@unicam.it", "password", "Anna Rossi");
        Giudice giudice =
                new Giudice("marco@unicam.it", "password", "Marco Bianchi");
        Mentore mentore =
                new Mentore("sara@unicam.it", "password", "Sara Verdi");
        Mentore secondoMentore =
                new Mentore("elena@unicam.it", "password", "Elena Gialli");

        staffRepository.salva(organizzatore);
        staffRepository.salva(giudice);
        staffRepository.salva(mentore);
        staffRepository.salva(secondoMentore);

        Utente primoUtente = new Utente("luca@studenti.unicam.it", "password", "Luca Neri");
        Utente secondoUtente = new Utente("giulia@studenti.unicam.it", "password", "Giulia Blu");

        Utente terzoUtente = new Utente("paolo@studenti.unicam.it", "password", "Paolo Gialli");

        utenteRepository.salva(primoUtente);
        utenteRepository.salva(secondoUtente);
        utenteRepository.salva(terzoUtente);

        LOG.info("=== Identificativi di prova ===");
        LOG.info("Organizzatore : {}", organizzatore.getId());
        LOG.info("Giudice       : {}", giudice.getId());
        LOG.info("Mentore       : {}", mentore.getId());
        LOG.info("Mentore 2     : {}", secondoMentore.getId());
        LOG.info("Utente 1      : {}", primoUtente.getId());
        LOG.info("Utente 2      : {}", secondoUtente.getId());
        LOG.info("Utente 3      : {}", terzoUtente.getId());
    }
}
