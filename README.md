# HackHub

Piattaforma per la gestione di hackathon, sviluppata come progetto del corso di Ingegneria del Software (UNICAM, a.a. 2025/26).

Gli hackathon seguono un ciclo di vita in quattro fasi (in iscrizione, in corso, in valutazione, concluso). La piattaforma permette di creare gli hackathon, formare i team, iscriverli, inviare e valutare le sottomissioni, chiedere supporto ai mentori, segnalare violazioni del regolamento e proclamare il vincitore, a cui viene erogato il premio.

Autori: Filippo Verdecchia, Andrea Cardinali.

## Avvio

Requisiti: Java 21. Maven non serve, il progetto usa il Maven Wrapper.

```
cd hackhub
./mvnw spring-boot:run        (Windows: .\mvnw.cmd spring-boot:run)
```

L'applicazione risponde su `http://localhost:8080`. All'avvio vengono creati alcuni account di prova (organizzatore, giudice, due mentori, tre utenti) e i loro identificativi vengono scritti nel log.

Test automatici:

```
cd hackhub
./mvnw test                   (Windows: .\mvnw.cmd test)
```

## Prova con Postman

La collection `postman/HackHub.postman_collection.json` contiene una richiesta per ogni caso d'uso.

1. Importa la collection in Postman.
2. Avvia l'applicazione e copia gli identificativi stampati nel log nelle variabili della collection: `idOrganizzatore`, `idGiudice`, `idMentore`, `idMentore2`, `idUtente1`, `idUtente2`.
3. `idHackathon`, `idTeam`, `idInvito` e `idRichiesta` si impostano da soli.
4. L'ordine consigliato per percorrere tutto il ciclo di vita è nella descrizione della collection.

## Iterazioni (Unified Process)

Il progetto è stato sviluppato in quattro iterazioni. Ognuna ha il proprio diagramma dei casi d'uso, le Use Case Description, il modello di analisi, i sequence diagram e i class diagram di progetto (cumulativi), tutti in `docs/vp/HACKHUB.vpp`. In ogni iterazione i diagrammi sono stati committati prima del codice, e la fine di ogni iterazione è marcata da un tag git.

| Iterazione | Tag | Casi d'uso |
|---|---|---|
| 1 | `iterazione-1` | Crea hackathon, Crea team, Iscrivi team a hackathon, Invia sottomissione, Valuta sottomissione |
| 2 | `iterazione-2` | Invita utente nel team, Accetta invito nel team, Consulta elenco hackathon |
| 3 | `iterazione-3` | Registrati, Accedi, Visualizza dettagli hackathon, Aggiungi mentore, Visualizza sottomissioni, Avanza fase hackathon, Proclama vincitore |
| 4 | `iterazione-4` | Richiedi supporto, Visualizza richieste di supporto, Proponi una call, Segnala violazione regolamento, Visualizza segnalazioni |

## Architettura

Architettura a strati in stile esagonale (porte e adattatori):

| Package | Contenuto |
|---|---|
| `api` | Controller REST, DTO di richiesta e risposta, gestore globale degli errori |
| `application` | Service, uno per area di casi d'uso, e porte (`application/port`): interfacce dei repository e dei sistemi esterni |
| `domain` | Modello di dominio: hackathon e suoi stati, team, inviti, sottomissioni, staff, richieste di supporto, segnalazioni |
| `infrastructure` | Repository in memoria, adapter verso i sistemi esterni, configurazione Spring e dati di esempio |

Dominio e service sono Java puro, senza annotazioni Spring: i collegamenti fra porte e implementazioni sono tutti in `infrastructure/config/ConfigurazioneApplicativa`.

## Design pattern

| Pattern | Dove | Perché |
|---|---|---|
| **State** (GoF) | `HackathonState`, `AbstractHackathonState`, `SubscriptionState`, `ProgressState`, `EvaluationState`, `EndedState` | Le operazioni ammesse dipendono dalla fase dell'hackathon. Ogni fase è una classe; `AbstractHackathonState` vieta tutto per default, ogni stato abilita solo ciò che gli compete. Niente `if` sulla fase sparsi nel codice |
| **Adapter** (GoF) | `SistemaPagamento` → `SistemaPagamentoAdapter` → `ServizioPagamentoEsterno` | Il service usa una porta con i concetti del dominio (team, premio); l'adapter traduce verso l'API del servizio esterno (identificativi, esito booleano) |
| **Adapter** (GoF) | `SistemaCalendar` → `CalendarAdapter` → `ServizioCalendarEsterno` | Stessa struttura per il Calendar a cui è delegata la prenotazione delle call |
| Simple Factory | `HackathonStateFactory` | Unico punto di creazione degli stati |
| Repository | `application/port/*Repository` e `InMemory*Repository` | Il dominio non conosce la persistenza (inversione delle dipendenze) |

Principi GRASP applicati: **Information Expert** (l'hackathon verifica organizzatore, mentori e team iscritti; l'invito verifica il destinatario; l'account verifica la password), **Creator** (la richiesta di supporto crea la propria call), **Controller** (controller REST come punto d'ingresso dei casi d'uso), **Low Coupling** e **High Cohesion** (service separati per area, porte piccole), **Pure Fabrication** (repository e adapter).

## Endpoint

| Caso d'uso | Metodo e percorso |
|---|---|
| Registrati | `POST /api/account/registrazione` |
| Accedi | `POST /api/account/accesso` |
| Crea hackathon | `POST /api/hackathons` |
| Consulta elenco hackathon | `GET /api/hackathons` |
| Visualizza dettagli hackathon | `GET /api/hackathons/{id}` |
| Iscrivi team a hackathon | `POST /api/hackathons/{id}/team/{idTeam}` |
| Avanza fase hackathon | `POST /api/hackathons/{id}/avanza` |
| Aggiungi mentore | `POST /api/hackathons/{id}/mentori` |
| Proclama vincitore | `POST /api/hackathons/{id}/vincitore` |
| Crea team | `POST /api/team` |
| Invita utente nel team | `POST /api/team/{idTeam}/inviti` |
| Accetta invito nel team | `POST /api/inviti/{idInvito}/accetta` |
| Invia sottomissione | `POST /api/hackathons/{idHackathon}/sottomissioni` |
| Visualizza sottomissioni | `GET /api/hackathons/{idHackathon}/sottomissioni?idMembroStaff=...` |
| Valuta sottomissione | `POST /api/hackathons/{idHackathon}/valutazioni` |
| Richiedi supporto | `POST /api/hackathons/{idHackathon}/richieste-supporto` |
| Visualizza richieste di supporto | `GET /api/hackathons/{idHackathon}/richieste-supporto?idMentore=...` |
| Proponi una call | `POST /api/hackathons/{idHackathon}/richieste-supporto/{idRichiesta}/call` |
| Segnala violazione regolamento | `POST /api/hackathons/{idHackathon}/segnalazioni` |
| Visualizza segnalazioni | `GET /api/hackathons/{idHackathon}/segnalazioni?idOrganizzatore=...` |

Codici di errore, gestiti da `GestoreErroriGlobale`:

| Codice | Quando |
|---|---|
| 400 Bad Request | dati mancanti o non validi, risorsa non trovata |
| 403 Forbidden | chi chiede non ha il permesso sulla risorsa (non è l'organizzatore, il mentore non è assegnato, ...) |
| 409 Conflict | operazione non ammessa nella fase corrente dell'hackathon |
| 502 Bad Gateway | il sistema di pagamento o il Calendar esterno non hanno eseguito l'operazione |

## Scelte progettuali e semplificazioni

- **Persistenza in memoria**: i dati vivono in mappe in memoria e si perdono al riavvio. La persistenza è dietro le porte repository, quindi si può sostituire senza toccare dominio e service.
- **Accesso semplificato**: "Accedi" verifica email e password e restituisce identificativo e tipo dell'account, senza token né sessione. Nelle richieste successive chi agisce si identifica con il proprio id (per esempio `idOrganizzatore`, `idMentore`).
- **Password**: è conservata come impronta SHA-256 e mai in chiaro. In un sistema reale si userebbe un algoritmo con salt come BCrypt.
- **Sistemi esterni simulati**: pagamento e Calendar sono simulati da `ServizioPagamentoEsterno` e `ServizioCalendarEsterno`, che rifiutano solo dati non validi.
- **Concorrenza**: le operazioni non sono protette da accessi concorrenti sullo stesso hackathon.
- **Dimensione del team**: il limite di membri è controllato all'iscrizione del team all'hackathon; un invito accettato dopo l'iscrizione non lo ricontrolla.
- **Hackathon come radice dell'aggregato**: la classe `Hackathon` tiene staff, team, sottomissioni, richieste di supporto e segnalazioni. È una scelta voluta (Information Expert): i controlli "il team è iscritto?" e "il mentore è assegnato?" richiedono quei dati. Il costo è una classe ampia.
- **Interfaccia degli stati**: con il pattern State ogni nuova operazione legata alla fase si aggiunge a `HackathonState` e `AbstractHackathonState`; il default che vieta tutto limita le modifiche agli stati che la consentono.
- **Elenco delle sottomissioni**: la risposta non riporta il team di ciascuna sottomissione, perché nel modello la sottomissione è associata al team tramite l'hackathon.
