# Modello dei dati (bozza F2)

Bozza di progettazione del 13/12/2026, conservata per documentare come e' nato il modello.
Il diagramma ER e il dizionario dei dati DEFINITIVI, generati dal database e quindi identici al DDL,
sono in [dizionario-dati.md](dizionario-dati.md).

## Diagramma ER

```mermaid
erDiagram
    ENTE ||--o{ SERVIZIO_CRITICO : eroga
    ENTE ||--o{ INCIDENTE : subisce
    SERVIZIO_CRITICO ||--o{ INCIDENTE : "colpito da"
    SERVIZIO_CRITICO ||--o{ REGOLA_SOGLIA : "ha soglie"
    FATTISPECIE ||--o{ REGOLA_SOGLIA : "attivata da"
    INCIDENTE ||--o{ MISURA_INCIDENTE : "misurato da"
    INCIDENTE ||--o{ QUALIFICAZIONE : "qualificato come"
    FATTISPECIE ||--o{ QUALIFICAZIONE : ""
    INCIDENTE ||--o{ CLASSIFICAZIONE : "classificato con"
    TC_VALORE ||--o{ CLASSIFICAZIONE : ""
    INCIDENTE ||--o{ DOCUMENTO : produce
    DOCUMENTO ||--o{ VERSIONE_DOCUMENTO : "ha versioni"
    INCIDENTE ||--o{ EVIDENZA : raccoglie
    EVIDENZA ||--o{ PASSAGGIO_CUSTODIA : "catena di custodia"
    INCIDENTE ||--o| SEGNALAZIONE_PG : "segnalato a"
    INCIDENTE ||--o{ SUGGERIMENTO_IA : riceve
    UTENTE ||--o{ AUDIT_LOG : compie
    TC_VERSIONE ||--o{ TC_MACROCATEGORIA : contiene
    TC_MACROCATEGORIA ||--o{ TC_PREDICATO : contiene
    TC_PREDICATO ||--o{ TC_SOTTO_PREDICATO : contiene
    TC_PREDICATO ||--o{ TC_VALORE : contiene
    TC_SOTTO_PREDICATO |o--o{ TC_VALORE : raggruppa

    ENTE { bigint id PK
           string nome
           string tipo_soggetto "ESSENZIALE o IMPORTANTE" }
    SERVIZIO_CRITICO { bigint id PK
           string codice "S1, S2, S3"
           string nome }
    FATTISPECIE { string codice PK "IS-1 ... IS-4"
           string descrizione
           boolean solo_essenziali }
    REGOLA_SOGLIA { bigint id PK
           string codice "R1 ... R6"
           string parametro "es. fermo_min"
           string operatore "es. maggiore"
           decimal valore_soglia
           boolean attiva }
    INCIDENTE { bigint id PK
           string titolo
           string descrizione
           timestamp data_evidenza
           boolean significativo
           string stato }
    MISURA_INCIDENTE { bigint id PK
           string parametro
           decimal valore }
    QUALIFICAZIONE { bigint id PK
           int numero
           timestamp data
           string motivo
           boolean corrente }
    CLASSIFICAZIONE { bigint id PK
           int numero
           string origine "MANUALE o IA_CONFERMATA" }
    DOCUMENTO { bigint id PK
           string tipo "PRE_NOTIFICA, NOTIFICA, RELAZIONE_FINALE"
           string stato "BOZZA o INVIATO"
           timestamp scadenza }
    VERSIONE_DOCUMENTO { bigint id PK
           int numero
           text contenuto_json
           string hash_sha256
           timestamp inviato_il }
    EVIDENZA { bigint id PK
           string descrizione
           string hash_sha256
           timestamp raccolta_il }
    PASSAGGIO_CUSTODIA { bigint id PK
           string da
           string a
           timestamp data
           string motivo }
    SEGNALAZIONE_PG { bigint id PK
           string articoli_cp
           string ufficio
           timestamp data }
    SUGGERIMENTO_IA { bigint id PK
           text proposta
           string decisione "ACCETTATO, CORRETTO, RIFIUTATO"
           timestamp data }
    UTENTE { bigint id PK
           string username
           string ruolo }
    AUDIT_LOG { bigint id PK
           string azione
           string entita
           timestamp data }
```

## Le tre idee principali

1. **Le soglie sono dati, non codice.** Ogni regola (R1-R6) è una riga di `regola_soglia`: parametro, operatore e valore.
   L'incidente registra le sue misure in `misura_incidente` (es. `fermo_min = 31`) e il motore confronta le due tabelle.
   Cambiare una soglia = modificare una riga.
2. **Un documento inviato non si tocca più.** `documento` è il "contenitore" (pre-notifica, notifica, relazione finale);
   ogni salvataggio crea una `versione_documento`. Al momento dell'invio la versione viene congelata con l'impronta SHA-256.
   Una correzione successiva crea una nuova versione, non modifica quella inviata.
3. **La riclassificazione lascia traccia.** `qualificazione` (la fattispecie IS) e `classificazione` (i valori della TC-ACN)
   sono numerate: quando l'incidente viene riqualificato si aggiunge una riga nuova con data e motivo, e la vecchia
   resta nello storico. La relazione finale mostra entrambe.

## Relazioni da ricordare

- Un **Comune** eroga più **servizi critici**; un **incidente** colpisce un servizio.
- Un incidente ha **più documenti**, ognuno con **più versioni**.
- Un incidente ha **più evidenze**, ognuna con la sua **catena di custodia**.
- La classificazione punta a `tc_valore`, quindi resta legata alla versione della tassonomia usata in quel momento.
