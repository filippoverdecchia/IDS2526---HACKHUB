package it.unicam.hackhub.application.hackathon;

import it.unicam.hackhub.application.port.HackathonRepository;
import it.unicam.hackhub.application.port.SistemaPagamento;
import it.unicam.hackhub.application.port.StaffRepository;
import it.unicam.hackhub.application.port.TeamRepository;
import it.unicam.hackhub.domain.hackathon.Hackathon;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.MembroStaff;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.staff.RuoloStaff;
import it.unicam.hackhub.domain.team.Team;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/**
 * Logica dei casi d'uso "Crea hackathon", "Iscrivi team a hackathon",
 * "Visualizza dettagli hackathon", "Aggiungi mentore", "Avanza fase hackathon"
 * e "Proclama vincitore".
 *
 * Il service verifica la coerenza dei dati in ingresso e l'esistenza dei
 * membri dello staff, poi delega al dominio. In particolare non decide se
 * l'iscrizione di un team sia consentita: quella e' una regola che dipende
 * dalla fase dell'evento e appartiene allo stato dell'hackathon.
 */
public class HackathonService {

    private final HackathonRepository hackathonRepository;
    private final StaffRepository staffRepository;
    private final TeamRepository teamRepository;
    private final SistemaPagamento sistemaPagamento;

    public HackathonService(HackathonRepository hackathonRepository,
                            StaffRepository staffRepository,
                            TeamRepository teamRepository,
                            SistemaPagamento sistemaPagamento) {
        this.hackathonRepository = hackathonRepository;
        this.staffRepository = staffRepository;
        this.teamRepository = teamRepository;
        this.sistemaPagamento = sistemaPagamento;
    }

    /**
     * Crea un nuovo hackathon, che nasce in fase di iscrizione.
     *
     * @throws IllegalArgumentException se i dati non sono coerenti,
     *                                  se il nome e' gia' in uso
     *                                  o se un membro dello staff non esiste
     *                                  o non ha il ruolo richiesto
     */
    public Hackathon crea(DatiHackathon dati) {
        validaDati(dati);

        Organizzatore organizzatore =
                caricaConRuolo(dati.idOrganizzatore(), Organizzatore.class, "Organizzatore");
        Giudice giudice =
                caricaConRuolo(dati.idGiudice(), Giudice.class, "Giudice");

        List<Mentore> mentori = caricaMentori(dati.idMentori());

        Hackathon hackathon = new Hackathon(
                dati.nome(), dati.regolamento(), dati.scadenzaIscrizioni(),
                dati.dataInizio(), dati.dataFine(), dati.luogo(),
                dati.premio(), dati.dimensioneMaxTeam(),
                organizzatore, giudice, mentori);

        return hackathonRepository.salva(hackathon);
    }

    /**
     * Iscrive un team a un hackathon.
     * Le regole sull'ammissibilita' dell'iscrizione (scadenza, dimensione
     * del team, doppia iscrizione) sono applicate dallo stato corrente
     * dell'hackathon.
     */
    public Hackathon iscriviTeam(UUID idHackathon, UUID idTeam) {
        Hackathon hackathon = caricaHackathon(idHackathon);

        Team team = teamRepository.trovaPerId(idTeam)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Team non trovato: " + idTeam));

        hackathon.iscriviTeam(team);
        return hackathonRepository.salva(hackathon);
    }

    /**
     * Fa avanzare l'hackathon alla fase successiva. Solo l'organizzatore
     * dell'hackathon puo' farlo; quali passaggi siano ammessi lo decide lo stato.
     */
    public Hackathon avanzaFase(UUID idHackathon, UUID idOrganizzatore) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        hackathon.verificaOrganizzatore(idOrganizzatore);
        hackathon.passaAlProssimoStato();
        return hackathonRepository.salva(hackathon);
    }

    /**
     * Aggiunge un mentore a un hackathon.
     *
     * @throws IllegalArgumentException se il mentore non esiste o ha un altro ruolo,
     *                                  se chi chiede non e' l'organizzatore
     *                                  o se il mentore e' gia' assegnato
     * @throws IllegalStateException    se l'hackathon e' concluso
     */
    public Hackathon aggiungiMentore(UUID idHackathon, UUID idOrganizzatore, UUID idMentore) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        Mentore mentore = caricaConRuolo(idMentore, Mentore.class, "Mentore");

        hackathon.aggiungiMentore(idOrganizzatore, mentore);
        return hackathonRepository.salva(hackathon);
    }

    /**
     * Proclama il vincitore, eroga il premio e conclude l'hackathon.
     *
     * Prima si verifica tutto, poi si paga, infine si cambia lo stato: se il
     * pagamento fallisce l'hackathon resta in valutazione e la proclamazione
     * puo' essere ripetuta.
     *
     * @throws IllegalArgumentException      se l'hackathon o il team non esistono,
     *                                       se chi chiede non e' l'organizzatore
     *                                       o se il team non e' iscritto o non ha sottomesso
     * @throws IllegalStateException         se l'hackathon non e' in valutazione
     *                                       o non tutte le sottomissioni sono valutate
     * @throws it.unicam.hackhub.application.port.PagamentoNonRiuscitoException
     *                                       se il sistema di pagamento rifiuta il pagamento
     */
    public Hackathon proclamaVincitore(UUID idHackathon, UUID idOrganizzatore, UUID idTeam) {
        Hackathon hackathon = caricaHackathon(idHackathon);
        Team team = teamRepository.trovaPerId(idTeam)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Team non trovato: " + idTeam));

        hackathon.verificaProclamazione(idOrganizzatore, team);
        BigDecimal premio = hackathon.getPremio();
        sistemaPagamento.erogaPremio(team, premio);
        hackathon.proclamaVincitore(team);

        return hackathonRepository.salva(hackathon);
    }

    public List<Hackathon> trovaTutti() {
        return hackathonRepository.trovaTutti();
    }

    public Hackathon trovaPerId(UUID idHackathon) {
        return caricaHackathon(idHackathon);
    }

    // ===== metodi di supporto =====

    private Hackathon caricaHackathon(UUID idHackathon) {
        return hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Hackathon non trovato: " + idHackathon));
    }

    /** Coerenza dei dati che nessun vincolo di formato puo' esprimere. */
    private void validaDati(DatiHackathon dati) {
        if (dati.nome() == null || dati.nome().isBlank()) {
            throw new IllegalArgumentException("Il nome dell'hackathon e' obbligatorio");
        }
        if (hackathonRepository.esisteConNome(dati.nome())) {
            throw new IllegalArgumentException(
                    "Esiste gia' un hackathon con il nome: " + dati.nome());
        }
        if (!dati.scadenzaIscrizioni().isBefore(dati.dataInizio())) {
            throw new IllegalArgumentException(
                    "La scadenza delle iscrizioni deve precedere la data di inizio");
        }
        if (!dati.dataInizio().isBefore(dati.dataFine())) {
            throw new IllegalArgumentException(
                    "La data di inizio deve precedere la data di fine");
        }
        if (dati.premio() == null || dati.premio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Il premio deve essere positivo");
        }
        if (dati.dimensioneMaxTeam() < 1) {
            throw new IllegalArgumentException(
                    "La dimensione massima del team deve essere almeno 1");
        }
        if (dati.idMentori() == null || dati.idMentori().isEmpty()) {
            throw new IllegalArgumentException("E' richiesto almeno un Mentore");
        }
    }

    /**
     * Carica i mentori con una sola richiesta al repository, come nel
     * sequence diagram SD_CreaHackathon, e verifica che ognuno esista,
     * compaia una sola volta e abbia il ruolo di mentore.
     */
    private List<Mentore> caricaMentori(List<UUID> idMentori) {
        if (new HashSet<>(idMentori).size() != idMentori.size()) {
            throw new IllegalArgumentException("Lo stesso mentore e' indicato piu' volte");
        }

        List<MembroStaff> trovati = staffRepository.trovaPerIds(idMentori);
        if (trovati.size() != idMentori.size()) {
            throw new IllegalArgumentException("Uno o piu' mentori non sono stati trovati");
        }

        List<Mentore> mentori = new ArrayList<>();
        for (MembroStaff membro : trovati) {
            if (membro.ruolo() != RuoloStaff.MENTORE) {
                throw new IllegalArgumentException(
                        "Il membro dello staff " + membro.getId() + " non ha il ruolo di Mentore");
            }
            mentori.add((Mentore) membro);
        }
        return mentori;
    }

    /**
     * Carica un membro dello staff verificando che ricopra il ruolo atteso:
     * un giudice non puo' essere indicato al posto di un mentore.
     */
    private <T extends MembroStaff> T caricaConRuolo(UUID id, Class<T> tipo, String ruolo) {
        MembroStaff membro = staffRepository.trovaPerId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        ruolo + " non trovato: " + id));

        if (!tipo.isInstance(membro)) {
            throw new IllegalArgumentException(
                    "Il membro dello staff " + id + " non ha il ruolo di " + ruolo);
        }
        return tipo.cast(membro);
    }
}
