package it.unicam.hackhub.domain.hackathon;

import it.unicam.hackhub.domain.OperazioneNonAutorizzataException;
import it.unicam.hackhub.domain.segnalazione.Segnalazione;
import it.unicam.hackhub.domain.sottomissione.Sottomissione;
import it.unicam.hackhub.domain.sottomissione.Valutazione;
import it.unicam.hackhub.domain.staff.Giudice;
import it.unicam.hackhub.domain.staff.MembroStaff;
import it.unicam.hackhub.domain.staff.Mentore;
import it.unicam.hackhub.domain.staff.Organizzatore;
import it.unicam.hackhub.domain.supporto.RichiestaSupporto;
import it.unicam.hackhub.domain.team.Team;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Entita' centrale del dominio e "Context" del pattern State.
 *
 * Non decide da se' quali operazioni siano permesse: delega allo stato
 * corrente, che consente solo cio' che la sua fase prevede. I metodi
 * associaXxx sono richiamati dagli stati quando l'operazione e' consentita.
 */
public class Hackathon {

    private final UUID id;
    private final String nome;
    private final String regolamento;
    private final LocalDate scadenzaIscrizioni;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;
    private final String luogo;
    private final BigDecimal premio;
    private final int dimensioneMaxTeam;

    private final Organizzatore organizzatore;
    private final Giudice giudice;
    private final List<Mentore> mentori;

    private final List<Team> teamIscritti = new ArrayList<>();
    private final Map<UUID, Sottomissione> sottomissioniPerTeam = new HashMap<>();
    private final List<RichiestaSupporto> richiesteSupporto = new ArrayList<>();
    private final List<Segnalazione> segnalazioni = new ArrayList<>();

    private Team vincitore;

    private HackathonState stato;

    public Hackathon(String nome, String regolamento, LocalDate scadenzaIscrizioni,
                     LocalDate dataInizio, LocalDate dataFine, String luogo,
                     BigDecimal premio, int dimensioneMaxTeam,
                     Organizzatore organizzatore, Giudice giudice, List<Mentore> mentori) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.regolamento = regolamento;
        this.scadenzaIscrizioni = scadenzaIscrizioni;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.luogo = luogo;
        this.premio = premio;
        this.dimensioneMaxTeam = dimensioneMaxTeam;
        this.organizzatore = organizzatore;
        this.giudice = giudice;
        this.mentori = new ArrayList<>(mentori);
        // ogni hackathon nasce in iscrizione; lo stato lo costruisce la factory
        this.stato = HackathonStateFactory.crea(HackathonStateType.IN_ISCRIZIONE, this);
    }

    // ===== operazioni delegate allo stato corrente =====

    public void passaAlProssimoStato() {
        stato.passaAlProssimoStato();
    }

    public void iscriviTeam(Team team) {
        stato.iscriviTeam(team);
    }

    public void aggiungiSottomissione(Team team, Sottomissione sottomissione) {
        stato.aggiungiSottomissione(team, sottomissione);
    }

    public void valutaSottomissione(Team team, Valutazione valutazione) {
        stato.valutaSottomissione(team, valutazione);
    }

    /** Registra la richiesta di supporto di un team, se la fase lo consente. */
    public void aggiungiRichiestaSupporto(RichiestaSupporto richiesta) {
        stato.aggiungiRichiestaSupporto(richiesta);
    }

    /** Registra la segnalazione di un mentore, se la fase lo consente. */
    public void aggiungiSegnalazione(Segnalazione segnalazione) {
        stato.aggiungiSegnalazione(segnalazione);
    }

    public HackathonStateType tipoStato() {
        return stato.tipo();
    }

    /**
     * Aggiunge un mentore allo staff dell'hackathon. Solo l'organizzatore
     * dell'evento puo' farlo; la fase in cui e' ammesso la decide lo stato.
     */
    public void aggiungiMentore(UUID idOrganizzatore, Mentore mentore) {
        verificaOrganizzatore(idOrganizzatore);
        stato.aggiungiMentore(mentore);
    }

    /**
     * Verifica che l'identificativo indicato sia quello dell'organizzatore
     * di questo hackathon. E' l'hackathon a conoscere il proprio
     * organizzatore, quindi e' lui a fare il controllo (Information Expert).
     *
     * @throws OperazioneNonAutorizzataException se non e' l'organizzatore dell'hackathon
     */
    public void verificaOrganizzatore(UUID idOrganizzatore) {
        if (!organizzatore.getId().equals(idOrganizzatore)) {
            throw new OperazioneNonAutorizzataException(
                    "Solo l'organizzatore dell'hackathon puo' eseguire questa operazione");
        }
    }

    /**
     * Verifica che il mentore indicato sia fra i mentori di questo hackathon
     * e lo restituisce (Information Expert: e' l'hackathon a conoscere il
     * proprio staff).
     *
     * @throws OperazioneNonAutorizzataException se il mentore non e' assegnato all'hackathon
     */
    public Mentore verificaMentore(UUID idMentore) {
        return mentori.stream()
                .filter(m -> m.getId().equals(idMentore))
                .findFirst()
                .orElseThrow(() -> new OperazioneNonAutorizzataException(
                        "Il mentore non e' assegnato a questo hackathon"));
    }

    /**
     * Controlla che nella fase corrente si possa proporre una call e che la
     * richiesta indicata la ammetta per la data e l'ora indicate. Non cambia
     * nulla: il service la chiama prima di prenotare lo slot sul Calendar.
     *
     * @return la richiesta di supporto a cui la call risponde
     * @throws IllegalArgumentException se la richiesta non esiste, ha gia' una call o la data non e' futura
     * @throws IllegalStateException    se l'hackathon non e' in corso
     */
    public RichiestaSupporto verificaPropostaCall(UUID idRichiesta, LocalDateTime dataOra) {
        stato.verificaPropostaCall();
        RichiestaSupporto richiesta = trovaRichiesta(idRichiesta);
        richiesta.verificaProposta(dataOra);
        return richiesta;
    }

    /**
     * Controlla che chi chiede sia l'organizzatore e che il team possa essere
     * proclamato vincitore nella fase corrente. Non cambia nulla: il service
     * la chiama prima di erogare il premio.
     */
    public void verificaProclamazione(UUID idOrganizzatore, Team team) {
        verificaOrganizzatore(idOrganizzatore);
        stato.verificaProclamazione(team);
    }

    /** Proclama il vincitore e conclude l'hackathon, se la fase lo consente. */
    public void proclamaVincitore(Team team) {
        stato.proclamaVincitore(team);
    }

    // ===== operazioni riservate agli oggetti-stato (package-private) =====

    /** Cambio di fase: nessuna classe fuori dal package puo' forzare lo stato. */
    void cambiaStato(HackathonState nuovoStato) {
        this.stato = nuovoStato;
    }

    /** Registra un nuovo mentore. Richiamato dagli stati che consentono l'aggiunta. */
    void associaMentore(Mentore mentore) {
        if (mentore == null) {
            throw new IllegalArgumentException("Il mentore da aggiungere non puo' essere nullo");
        }
        boolean giaAssegnato = mentori.stream()
                .anyMatch(m -> m.getId().equals(mentore.getId()));
        if (giaAssegnato) {
            throw new IllegalArgumentException(
                    "Il mentore " + mentore.getNome() + " e' gia' assegnato a questo hackathon");
        }
        mentori.add(mentore);
    }

    /** Registra il team vincitore. Richiamato da EvaluationState. */
    void associaVincitore(Team team) {
        this.vincitore = team;
    }

    /** Registra una richiesta di supporto. Richiamato da ProgressState. */
    void associaRichiestaSupporto(RichiestaSupporto richiesta) {
        richiesteSupporto.add(richiesta);
    }

    /** Registra una segnalazione. Richiamato da ProgressState ed EvaluationState. */
    void associaSegnalazione(Segnalazione segnalazione) {
        segnalazioni.add(segnalazione);
    }

    /** Registra un team fra gli iscritti. Richiamato da SubscriptionState. */
    void associaTeam(Team team) {
        teamIscritti.add(team);
    }

    /** Registra la sottomissione di un team. Richiamato da ProgressState. */
    void associaSottomissione(Team team, Sottomissione sottomissione) {
        sottomissioniPerTeam.put(team.getId(), sottomissione);
    }

    /** Assegna una valutazione alla sottomissione di un team. Richiamato da EvaluationState. */
    void associaValutazione(Team team, Valutazione valutazione) {
        Sottomissione sottomissione = sottomissioneDi(team)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Il team " + team.getNome() + " non ha inviato alcuna sottomissione"));
        sottomissione.assegnaValutazione(valutazione);
    }

    // ===== interrogazioni usate dagli stati =====

    /** Verifica se un team risulta iscritto a questo hackathon. */
    public boolean isTeamIscritto(Team team) {
        return teamIscritti.stream()
                .anyMatch(t -> t.getId().equals(team.getId()));
    }

    /** Sottomissione inviata da un team, vuota se il team non ha ancora sottomesso. */
    public Optional<Sottomissione> sottomissioneDi(Team team) {
        return Optional.ofNullable(sottomissioniPerTeam.get(team.getId()));
    }

    /**
     * Verifica se un membro dello staff e' assegnato a questo hackathon:
     * come organizzatore, come giudice o come uno dei mentori.
     */
    public boolean isAssegnato(MembroStaff membro) {
        if (membro == null) {
            return false;
        }
        UUID id = membro.getId();
        return organizzatore.getId().equals(id)
                || giudice.getId().equals(id)
                || mentori.stream().anyMatch(m -> m.getId().equals(id));
    }

    /** Sottomissioni ricevute, una per ogni team che ha inviato il proprio elaborato. */
    public List<Sottomissione> getSottomissioni() {
        return List.copyOf(sottomissioniPerTeam.values());
    }

    /** Richieste di supporto inviate dai team, nell'ordine di arrivo. */
    public List<RichiestaSupporto> getRichiesteSupporto() {
        return List.copyOf(richiesteSupporto);
    }

    /** Segnalazioni inviate dai mentori, nell'ordine di arrivo. */
    public List<Segnalazione> getSegnalazioni() {
        return List.copyOf(segnalazioni);
    }

    /** Richiesta di supporto con l'identificativo indicato. */
    public RichiestaSupporto trovaRichiesta(UUID idRichiesta) {
        return richiesteSupporto.stream()
                .filter(r -> r.getId().equals(idRichiesta))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Richiesta di supporto non trovata: " + idRichiesta));
    }

    public int numeroTeamIscritti() {
        return teamIscritti.size();
    }

    // ===== getter =====

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getRegolamento() { return regolamento; }
    public LocalDate getScadenzaIscrizioni() { return scadenzaIscrizioni; }
    public LocalDate getDataInizio() { return dataInizio; }
    public LocalDate getDataFine() { return dataFine; }
    public String getLuogo() { return luogo; }
    public BigDecimal getPremio() { return premio; }
    public int getDimensioneMaxTeam() { return dimensioneMaxTeam; }
    public Organizzatore getOrganizzatore() { return organizzatore; }
    public Giudice getGiudice() { return giudice; }
    public List<Mentore> getMentori() { return Collections.unmodifiableList(mentori); }

    /** Vuoto finche' il vincitore non e' stato proclamato. */
    public Optional<Team> getVincitore() {
        return Optional.ofNullable(vincitore);
    }

    public List<Team> getTeamIscritti() {
        return Collections.unmodifiableList(teamIscritti);
    }
}
