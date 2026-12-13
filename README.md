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

- http://localhost:8080 – interfaccia web
- http://localhost:8080/api/info – endpoint REST di prova
- http://localhost:8080/h2-console – console del database (JDBC URL `jdbc:h2:mem:notifiche`, utente `sa`, password vuota)

Da IntelliJ: apri la cartella del progetto, attendi l'import di Maven e avvia
`NotificheCsirtApplication` con il tasto ▶ accanto al metodo `main`.

## Documentazione

- [Tassonomia ACN: acquisizione e discrepanze](docs/tassonomia/discrepanze.md)
- [Registro delle ore](docs/registro-ore.md)
- [Bibliografia e fonti](docs/bibliografia.md)
- [Scaletta del project work](docs/scaletta.md)
- [Modello dei dati (bozza)](docs/modello-dati.md)
- [Architettura](docs/architettura.md)
- [Registro delle decisioni](docs/decisioni.md)

## Test

```bash
./mvnw test
```

## Profilo PostgreSQL

```bash
DB_URL=jdbc:postgresql://localhost:5432/notifiche DB_USER=notifiche DB_PASSWORD=... \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```
