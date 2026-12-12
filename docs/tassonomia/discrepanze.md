# Tassonomia ACN: acquisizione e tabella delle discrepanze

## Documento acquisito

| Campo | Valore |
| --- | --- |
| Documento | "La Tassonomia Cyber dell'ACN" (TC-ACN), TLP:CLEAR |
| Versione | 2.0, novembre 2025 (1.0: novembre 2024) |
| Data di acquisizione | 12/12/2026 |
| Copia | [ACN_Tassonomia_Cyber_v2.0_acquisita_2026-12-12.pdf](ACN_Tassonomia_Cyber_v2.0_acquisita_2026-12-12.pdf) |
| Dati estratti | [tc-acn-2.0.csv](tc-acn-2.0.csv) |
| Migrazione | `src/main/resources/db/migration/V3__tassonomia_acn_2_0.sql` |

## Conteggio

Il documento dichiara 219 valori, 21 predicati, 4 macrocategorie e 19 sotto-predicati
(solo per "Involved Asset"). Query di conteggio: `GET /api/tassonomia/conteggio?versione=2.0`,
verificata dal test `TassonomiaConteggioTest`.

| Elemento | Documento ACN | Caricati nel database |
| --- | --- | --- |
| Macrocategorie | 4 | 4 |
| Predicati | 21 | 21 |
| Sotto-predicati | 19 | 19 |
| Valori | 219 | 219 |

Query SQL equivalente (console H2):

```sql
SELECT v.codice,
       (SELECT COUNT(*) FROM tc_macrocategoria m WHERE m.versione_id = v.id) AS macrocategorie,
       (SELECT COUNT(*) FROM tc_predicato p JOIN tc_macrocategoria m ON p.macrocategoria_id = m.id
         WHERE m.versione_id = v.id) AS predicati,
       (SELECT COUNT(*) FROM tc_sotto_predicato s JOIN tc_predicato p ON s.predicato_id = p.id
         JOIN tc_macrocategoria m ON p.macrocategoria_id = m.id WHERE m.versione_id = v.id) AS sotto_predicati,
       (SELECT COUNT(*) FROM tc_valore x WHERE x.versione_id = v.id) AS valori
FROM tc_versione v;
```

## Tabella delle discrepanze

| # | Voce di origine (documento ACN) | Adattamento nel modello | Motivazione |
| --- | --- | --- | --- |
| D1 | Versione: la versione più recente della TC-ACN reperita il 12/12/2026 è la 2.0 (novembre 2025). La "tassonomia" adottata da ACN il 9/2/2026 (GU n. 39 del 17/2/2026) non è una nuova versione della TC-ACN ma un atto distinto per la L. 90/2024 (vedi D11) | Caricata la TC-ACN 2.0. Il modello tiene più versioni insieme (`tc_versione`, flag `attiva`) | Una nuova versione si aggiunge con un nuovo CSV e una nuova migrazione, senza toccare il codice; gli incidenti già classificati restano legati alla loro versione |
| D2 | Il codice del predicato "Active Scanning" è `AC`, uguale al codice della macrocategoria "Additional Context" `AC` | I codici dei predicati sono salvati qualificati: `TT:AC`, `BC:IM`, ... | Evita ambiguità nelle ricerche e nelle chiavi univoche |
| D3 | Il livello "sotto-predicato" esiste solo per "Involved Asset" (19 gruppi) | Tabella `tc_sotto_predicato` con chiave esterna facoltativa su `tc_valore` | Un livello obbligatorio per tutti i predicati avrebbe richiesto sotto-predicati fittizi |
| D4 | Il documento non assegna un codice ai sotto-predicati, solo un nome (es. "Hardware – Network Device") | Codice derivato dal prefisso dei valori: `AC:IN_HW-ND` | Serve una chiave stabile; il prefisso è già usato dall'ACN nei codici dei valori |
| D5 | Omonimie: "Availability" è sia valore di Impact (`BC:IM_AV`) sia predicato di Threat Type (`TT:AV`); lo stesso per "Data Exposure" (`BC:IM_DE` e `TT:DE`). Il documento chiede di specificare il predicato Availability quando si sceglie `BC:IM_AV` | Valori e predicati restano distinti; la regola "se Impact = Availability, indicare un valore di TT:AV" sarà una validazione lato server | Rispetta il documento e impedisce classificazioni incomplete |
| D6 | La TC-ACN non contiene le fattispecie di incidente significativo IS-1…IS-4, che derivano dalla Determinazione ACN 379907/2025 | Tabella separata delle fattispecie, con una corrispondenza suggerita verso Impact: IS-1 → `BC:IM_DX`/`BC:IM_DE`, IS-2 → `BC:IM_DM`, IS-3 → `BC:IM_AV`, IS-4 → `BC:IM_AC`/`BC:IM_SY` | Sono due classificazioni diverse: la prima decide se notificare, la seconda descrive l'evento. La corrispondenza è un suggerimento, non un vincolo |
| D7 | Il predicato Severity ha i valori High, Medium, Low, None; la notifica delle 72 ore chiede una "valutazione iniziale della gravità" | Il campo gravità della notifica usa i valori di `BC:SE` | Un solo vocabolario per la gravità, coerente con la tassonomia |
| D8 | Ogni predicato ha un valore "Other" | Se si sceglie un valore "Other" la descrizione libera diventa obbligatoria | Un "Other" senza spiegazione non aiuta il CSIRT |
| D9 | Nomi dei valori in inglese, descrizioni in italiano | Nomi e codici mantenuti in originale; l'interfaccia mostra la descrizione italiana | La fedeltà ai codici ufficiali vale più della traduzione |
| D10 | Il documento cita una versione JSON della tassonomia, ma la copia acquisita non riporta il collegamento | Dati estratti dal testo del PDF ([tc-acn-2.0.csv](tc-acn-2.0.csv)) e verificati con il conteggio | La copia allegata resta la fonte; il conteggio garantisce che l'estrazione sia completa |
| D11 | La traccia parla di "tassonomia degli incidenti adottata dall'ACN". Esistono due documenti: la TC-ACN (219 valori, descrive l'evento) e la Determina ACN del 9/2/2026, "Tassonomia degli incidenti" per la L. 90/2024 (IS-1, IS-2, IS-3, coerenti con l'allegato 3 della Det. 379907/2025) | Si usano entrambi: le fattispecie IS decidono se notificare (tabella `fattispecie`), la TC-ACN classifica l'evento nei documenti | Sono complementari. Per i soggetti NIS la notifica ex art. 25 D.Lgs. 138/2024 assolve anche l'obbligo della L. 90/2024 (art. 1 c. 2 della Determina) |
| D12 | Determina ACN 9/2/2026: il 12/12/2026 il testo completo e il PDF non sono scaricabili dalla Gazzetta Ufficiale | Riferimento GU (n. 39 del 17/02/2026, cod. 26A00713) come fonte; contenuto verificato su un estratto della Gazzetta e riassunto in [determina-ACN-2026-02-09.md](determina-ACN-2026-02-09.md) | Le fattispecie IS-1…IS-3 coincidono con l'allegato 3 della Det. 379907/2025, quindi il modello non cambia; il punto va ricontrollato prima della consegna |
