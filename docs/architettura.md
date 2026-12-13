# Architettura

```mermaid
flowchart LR
    U[Operatore / Referente CSIRT<br/>browser] -->|HTTP| FE[Frontend<br/>HTML + JavaScript]
    FE -->|API REST JSON| C[Controller<br/>riceve le richieste]
    C --> S[Service<br/>regole, scadenze, validazione]
    S --> R[Repository<br/>Spring Data JPA]
    R --> DB[(Database<br/>H2 in sviluppo<br/>PostgreSQL in produzione)]
    F[Flyway<br/>migrazioni e tassonomia] --> DB
    S --> PDF[Export PDF e JSON]
    S -.->|testo pseudonimizzato| IA[Assistente IA<br/>facoltativo]
```

| Strato | Cosa fa | Esempio nel progetto |
| --- | --- | --- |
| Frontend | Pagine che l'operatore usa nel browser | compilazione guidata della pre-notifica |
| Controller | Riceve la richiesta e restituisce JSON | `TassonomiaController` (`/api/tassonomia/...`) |
| Service | Logica: soglie, scadenze, validazione, invio | `TassonomiaService` |
| Repository | Legge e scrive nel database | `TcValoreRepository` |
| Database | Conserva i dati, applica i vincoli | tabelle `tc_*`, `incidente`, `documento` ... |

Ogni strato parla solo con quello sotto: il controller non tocca mai il database direttamente.
Avvio: un solo eseguibile Spring Boot (server web integrato), build con Maven.
