# Notifiche CSIRT – Project Work PW 29

Web application full stack in Java per redigere e gestire le notifiche di incidente significativo
da trasmettere al CSIRT Italia (D.Lgs. 138/2024, NIS2), secondo la tassonomia ACN.

Caso di studio: **Comune di Mediolano**, ente fittizio ispirato a una grande città capoluogo.

Project Work – CdS Informatica per le Aziende Digitali (L-31), Università Telematica Pegaso.

## Stack

- Java 21, Spring Boot 4 (API REST, validazione)
- Spring Data JPA + Flyway (migrazioni dello schema e della tassonomia)
- H2 in memoria per lo sviluppo, PostgreSQL per il profilo `prod`
- Frontend HTML + JavaScript servito dalla stessa applicazione
- Maven (wrapper incluso), JUnit 5

## Avvio

Requisito: JDK 21. Maven non serve, c'è il wrapper.

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Poi apri:

- http://localhost:8080/incidenti.html – fascicoli degli incidenti
- http://localhost:8080/api/info – endpoint REST di prova
- http://localhost:8080/h2-console – console del database, solo per `admin` (JDBC URL `jdbc:h2:mem:notifiche`, utente `sa`, password vuota)

### Utenti di prova

Valgono solo in sviluppo; in produzione si cambiano con le variabili `PW_OPERATORE`, `PW_REFERENTE`, `PW_ADMIN`.

| Utente | Password | Ruolo | Cosa può fare |
| --- | --- | --- | --- |
| `operatore` | `operatore` | OPERATORE | apre incidenti, compila le bozze |
| `referente` | `referente` | OPERATORE + REFERENTE | in più invia i documenti e riclassifica |
| `admin` | `admin` | ADMIN | console del database; non invia notifiche |

Da IntelliJ: apri la cartella del progetto, attendi l'import di Maven e avvia
`NotificheCsirtApplication` con il tasto ▶ accanto al metodo `main`.

### Assistente di classificazione (RF11)

Nel fascicolo, il pulsante "Suggerisci classificazione" propone codici della tassonomia ACN, ognuno con il motivo.
Il documento cambia solo quando una persona sceglie i codici e li applica. Prima dell'analisi il testo viene
pseudonimizzato (e-mail, telefoni, codici fiscali, targhe, IBAN; gli indirizzi IP restano perche' sono indicatori).

- Motore `LOCALE`: parole chiave, sempre attivo, nessun dato esce dal server.
- Motore `CLAUDE`: spento di default. Si accende avviando l'applicazione con la variabile d'ambiente
  `ANTHROPIC_API_KEY` (chiave creata su console.anthropic.com). Modello in `app.ia.claude.modello`.

## Documentazione

- [Tassonomia ACN: acquisizione e discrepanze](docs/tassonomia/discrepanze.md)
- [Registro delle ore](docs/registro-ore.md)
- [Bibliografia e fonti](docs/bibliografia.md)
- [Scaletta del project work](docs/scaletta.md)
- [Diagramma ER e dizionario dei dati](docs/dizionario-dati.md) (generati dal database)
- [Modello dei dati (bozza di progettazione)](docs/modello-dati.md)
- [Architettura](docs/architettura.md)
- [Registro delle decisioni](docs/decisioni.md)
- [Matrice dei campi per adempimento](docs/matrice-campi.md) (generata dal codice)
- [Scenario simulato: traccia di esecuzione](docs/scenario/traccia-esecuzione.md) (generata dal test ScenarioMediolanoTest)

## Test

```bash
./mvnw test
```

## Profilo PostgreSQL

```bash
DB_URL=jdbc:postgresql://localhost:5432/notifiche DB_USER=notifiche DB_PASSWORD=... \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```
