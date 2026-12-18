# Diagramma ER e dizionario dei dati

File generato dal test DizionarioDatiTest leggendo il database creato dalle migrazioni Flyway:
coincide quindi con il DDL. Non modificarlo a mano.

## Diagramma ER

```mermaid
erDiagram
    DOCUMENTO ||--o{ AUDIT_LOG : "documento_id"
    INCIDENTE ||--o{ AUDIT_LOG : "incidente_id"
    AUDIT_LOG {
        bigint id PK
        timestamp quando
        varchar utente
        varchar azione
        bigint incidente_id FK
        bigint documento_id FK
        varchar dettagli
    }
    REGOLA_SOGLIA ||--o{ CONDIZIONE_SOGLIA : "regola_id"
    CONDIZIONE_SOGLIA {
        bigint id PK
        bigint regola_id FK
        integer gruppo
        varchar parametro
        varchar operatore
        decimal valore
    }
    INCIDENTE ||--o{ DOCUMENTO : "incidente_id"
    DOCUMENTO {
        bigint id PK
        bigint incidente_id FK
        varchar tipo
        varchar stato
        timestamp scadenza
    }
    ENTE {
        bigint id PK
        varchar nome
        varchar tipo_soggetto
    }
    INCIDENTE ||--o{ EVIDENZA : "incidente_id"
    EVIDENZA {
        bigint id PK
        bigint incidente_id FK
        integer numero
        varchar descrizione
        varchar fonte
        varchar nome_file
        varchar tipo_mime
        bigint dimensione
        varchar sha256
        timestamp acquisita_il
        varchar acquisita_da
        varchar percorso
    }
    FATTISPECIE {
        varchar codice PK
        varchar descrizione
        boolean solo_essenziali
        varchar fonte
    }
    ENTE ||--o{ INCIDENTE : "ente_id"
    SERVIZIO_CRITICO ||--o{ INCIDENTE : "servizio_id"
    INCIDENTE {
        bigint id PK
        bigint ente_id FK
        bigint servizio_id FK
        varchar titolo
        varchar descrizione
        timestamp data_evidenza
        timestamp data_registrazione
        boolean significativo
        varchar stato
    }
    INFO_VERSIONE {
        integer id PK
        varchar descrizione
    }
    INCIDENTE ||--o{ MISURA_INCIDENTE : "incidente_id"
    MISURA_INCIDENTE {
        bigint id PK
        bigint incidente_id FK
        varchar parametro
        decimal valore
    }
    EVIDENZA ||--o{ PASSAGGIO_CUSTODIA : "evidenza_id"
    PASSAGGIO_CUSTODIA {
        bigint id PK
        bigint evidenza_id FK
        integer numero
        timestamp data
        varchar da_chi
        varchar a_chi
        varchar motivo
        boolean impronta_integra
        varchar registrato_da
    }
    FATTISPECIE ||--o{ QUALIFICAZIONE : "fattispecie_codice"
    INCIDENTE ||--o{ QUALIFICAZIONE : "incidente_id"
    QUALIFICAZIONE {
        bigint id PK
        bigint incidente_id FK
        integer numero
        varchar fattispecie_codice FK
        varchar regola_codice
        timestamp data
        varchar motivo
        boolean corrente
    }
    FATTISPECIE ||--o{ REGOLA_SOGLIA : "fattispecie_codice"
    SERVIZIO_CRITICO ||--o{ REGOLA_SOGLIA : "servizio_id"
    REGOLA_SOGLIA {
        bigint id PK
        varchar codice
        varchar fattispecie_codice FK
        bigint servizio_id FK
        varchar descrizione
        varchar motivazione
        boolean attiva
    }
    INCIDENTE ||--o{ SEGNALAZIONE_PG : "incidente_id"
    VALUTAZIONE_PENALE ||--o{ SEGNALAZIONE_PG : "valutazione_id"
    SEGNALAZIONE_PG {
        bigint id PK
        bigint incidente_id FK
        bigint valutazione_id FK
        timestamp data_invio
        varchar destinatario
        varchar riferimento
        varchar note
        varchar utente
        timestamp registrata_il
    }
    ENTE ||--o{ SERVIZIO_CRITICO : "ente_id"
    SERVIZIO_CRITICO {
        bigint id PK
        bigint ente_id FK
        varchar codice
        varchar nome
        varchar descrizione
    }
    DOCUMENTO ||--o{ SUGGERIMENTO_IA : "documento_id"
    INCIDENTE ||--o{ SUGGERIMENTO_IA : "incidente_id"
    SUGGERIMENTO_IA {
        bigint id PK
        bigint incidente_id FK
        bigint documento_id FK
        timestamp creato_il
        varchar richiesto_da
        varchar motore
        character_large_object testo_analizzato
        integer dati_mascherati
        character_large_object proposte_json
        varchar stato
        varchar deciso_da
        timestamp deciso_il
        varchar codici_accettati
    }
    TC_VERSIONE ||--o{ TC_MACROCATEGORIA : "versione_id"
    TC_MACROCATEGORIA {
        bigint id PK
        bigint versione_id FK
        varchar codice
        varchar nome
    }
    TC_MACROCATEGORIA ||--o{ TC_PREDICATO : "macrocategoria_id"
    TC_PREDICATO {
        bigint id PK
        bigint macrocategoria_id FK
        varchar codice
        varchar nome
        varchar sezione
    }
    TC_PREDICATO ||--o{ TC_SOTTO_PREDICATO : "predicato_id"
    TC_SOTTO_PREDICATO {
        bigint id PK
        bigint predicato_id FK
        varchar codice
        varchar nome
    }
    TC_PREDICATO ||--o{ TC_VALORE : "predicato_id"
    TC_SOTTO_PREDICATO ||--o{ TC_VALORE : "sotto_predicato_id"
    TC_VERSIONE ||--o{ TC_VALORE : "versione_id"
    TC_VALORE {
        bigint id PK
        bigint versione_id FK
        bigint predicato_id FK
        bigint sotto_predicato_id FK
        varchar codice
        varchar nome
        varchar sezione
        varchar descrizione
    }
    TC_VERSIONE {
        bigint id PK
        varchar codice
        varchar data_pubblicazione
        date data_acquisizione
        varchar fonte
        boolean attiva
    }
    INCIDENTE ||--o{ VALUTAZIONE_PENALE : "incidente_id"
    VALUTAZIONE_PENALE {
        bigint id PK
        bigint incidente_id FK
        integer numero
        timestamp data
        varchar utente
        varchar indicatori
        boolean interesse_pubblico
        varchar ipotesi
        varchar esito
        varchar motivazione
    }
    DOCUMENTO ||--o{ VERSIONE_DOCUMENTO : "documento_id"
    VERSIONE_DOCUMENTO {
        bigint id PK
        bigint documento_id FK
        integer numero
        character_large_object contenuto_json
        timestamp creata_il
        timestamp inviata_il
        varchar hash_sha256
    }
```

## Dizionario dei dati

### audit_log

Registro delle operazioni: chi, cosa, quando

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| quando | timestamp | si' |  |
| utente | varchar(50) | si' |  |
| azione | varchar(40) | si' |  |
| incidente_id | bigint | no | FK -> incidente |
| documento_id | bigint | no | FK -> documento |
| dettagli | varchar(2000) | no |  |

### condizione_soglia

Condizioni delle regole: gruppi in OR, condizioni dello stesso gruppo in AND

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| regola_id | bigint | si' | FK -> regola_soglia |
| gruppo | integer | si' |  |
| parametro | varchar(50) | si' |  |
| operatore | varchar(2) | si' |  |
| valore | decimal | si' |  |

### documento

I tre adempimenti verso il CSIRT Italia, con stato e scadenza

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| tipo | varchar(30) | si' |  |
| stato | varchar(20) | si' |  |
| scadenza | timestamp | no |  |

### ente

Il soggetto NIS (Comune di Mediolano), essenziale o importante

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| nome | varchar(200) | si' |  |
| tipo_soggetto | varchar(20) | si' |  |

### evidenza

Evidenze digitali con impronta SHA-256

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| numero | integer | si' |  |
| descrizione | varchar(1000) | si' |  |
| fonte | varchar(200) | si' |  |
| nome_file | varchar(255) | si' |  |
| tipo_mime | varchar(100) | no |  |
| dimensione | bigint | si' |  |
| sha256 | varchar(64) | si' |  |
| acquisita_il | timestamp | si' |  |
| acquisita_da | varchar(50) | si' |  |
| percorso | varchar(500) | si' |  |

### fattispecie

Fattispecie di incidente significativo IS-1 ... IS-4

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| codice | varchar(10) | si' | PK |
| descrizione | varchar(500) | si' |  |
| solo_essenziali | boolean | si' |  |
| fonte | varchar(200) | si' |  |

### incidente

Il fascicolo dell'incidente

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| ente_id | bigint | si' | FK -> ente |
| servizio_id | bigint | si' | FK -> servizio_critico |
| titolo | varchar(200) | si' |  |
| descrizione | varchar(4000) | si' |  |
| data_evidenza | timestamp | si' |  |
| data_registrazione | timestamp | si' |  |
| significativo | boolean | si' |  |
| stato | varchar(20) | si' |  |

### info_versione

Versione dell'applicazione (prova di avvio)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | integer | si' | PK |
| descrizione | varchar(200) | si' |  |

### misura_incidente

Valori rilevati sull'incidente (es. fermo_min)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| parametro | varchar(50) | si' |  |
| valore | decimal | si' |  |

### passaggio_custodia

Catena di custodia delle evidenze

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| evidenza_id | bigint | si' | FK -> evidenza |
| numero | integer | si' |  |
| data | timestamp | si' |  |
| da_chi | varchar(200) | si' |  |
| a_chi | varchar(200) | si' |  |
| motivo | varchar(500) | si' |  |
| impronta_integra | boolean | si' |  |
| registrato_da | varchar(50) | si' |  |

### qualificazione

Storico delle qualificazioni IS-x (la riclassificazione aggiunge righe)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| numero | integer | si' |  |
| fattispecie_codice | varchar(10) | si' | FK -> fattispecie |
| regola_codice | varchar(10) | no |  |
| data | timestamp | si' |  |
| motivo | varchar(1000) | si' |  |
| corrente | boolean | si' |  |

### regola_soglia

Regole di significativita' R1-R6, salvate come dati

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| codice | varchar(10) | si' |  |
| fattispecie_codice | varchar(10) | si' | FK -> fattispecie |
| servizio_id | bigint | no | FK -> servizio_critico |
| descrizione | varchar(500) | si' |  |
| motivazione | varchar(1000) | si' |  |
| attiva | boolean | si' |  |

### segnalazione_pg

Estremi della segnalazione all'autorita'

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| valutazione_id | bigint | si' | FK -> valutazione_penale |
| data_invio | timestamp | si' |  |
| destinatario | varchar(200) | si' |  |
| riferimento | varchar(100) | si' |  |
| note | varchar(2000) | no |  |
| utente | varchar(50) | si' |  |
| registrata_il | timestamp | si' |  |

### servizio_critico

Servizi critici dell'ente (S1, S2, S3)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| ente_id | bigint | si' | FK -> ente |
| codice | varchar(10) | si' |  |
| nome | varchar(200) | si' |  |
| descrizione | varchar(1000) | si' |  |

### suggerimento_ia



| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| documento_id | bigint | si' | FK -> documento |
| creato_il | timestamp | si' |  |
| richiesto_da | varchar(50) | si' |  |
| motore | varchar(20) | si' |  |
| testo_analizzato | character large object(2147483647) | si' |  |
| dati_mascherati | integer | si' |  |
| proposte_json | character large object(2147483647) | si' |  |
| stato | varchar(10) | si' |  |
| deciso_da | varchar(50) | no |  |
| deciso_il | timestamp | no |  |
| codici_accettati | varchar(1000) | no |  |

### tc_macrocategoria

Macrocategorie della tassonomia (BC, TT, TA, AC)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| versione_id | bigint | si' | FK -> tc_versione |
| codice | varchar(10) | si' |  |
| nome | varchar(100) | si' |  |

### tc_predicato

Predicati della tassonomia (es. BC:IM Impact)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| macrocategoria_id | bigint | si' | FK -> tc_macrocategoria |
| codice | varchar(10) | si' |  |
| nome | varchar(100) | si' |  |
| sezione | varchar(20) | si' |  |

### tc_sotto_predicato

Sotto-predicati (solo per Involved Asset)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| predicato_id | bigint | si' | FK -> tc_predicato |
| codice | varchar(20) | si' |  |
| nome | varchar(100) | si' |  |

### tc_valore

Valori della tassonomia (219 nella versione 2.0)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| versione_id | bigint | si' | FK -> tc_versione |
| predicato_id | bigint | si' | FK -> tc_predicato |
| sotto_predicato_id | bigint | no | FK -> tc_sotto_predicato |
| codice | varchar(30) | si' |  |
| nome | varchar(150) | si' |  |
| sezione | varchar(20) | si' |  |
| descrizione | varchar(2000) | si' |  |

### tc_versione

Versioni della Tassonomia Cyber ACN caricate, con data di acquisizione

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| codice | varchar(20) | si' |  |
| data_pubblicazione | varchar(20) | si' |  |
| data_acquisizione | date | si' |  |
| fonte | varchar(300) | si' |  |
| attiva | boolean | si' |  |

### valutazione_penale

Valutazioni della rilevanza penale (storico)

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| incidente_id | bigint | si' | FK -> incidente |
| numero | integer | si' |  |
| data | timestamp | si' |  |
| utente | varchar(50) | si' |  |
| indicatori | varchar(200) | si' |  |
| interesse_pubblico | boolean | si' |  |
| ipotesi | varchar(500) | si' |  |
| esito | varchar(20) | si' |  |
| motivazione | varchar(2000) | si' |  |

### versione_documento

Versioni del contenuto; quella inviata ha data e impronta SHA-256

| Colonna | Tipo | Obbligatoria | Chiave |
| --- | --- | --- | --- |
| id | bigint | si' | PK |
| documento_id | bigint | si' | FK -> documento |
| numero | integer | si' |  |
| contenuto_json | character large object(2147483647) | si' |  |
| creata_il | timestamp | si' |  |
| inviata_il | timestamp | no |  |
| hash_sha256 | varchar(64) | no |  |

