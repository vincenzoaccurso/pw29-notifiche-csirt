# Matrice dei campi per adempimento

File generato dal codice (classe MatriceCampi): non modificarlo a mano.
O = obbligatorio, F = facoltativo, - = non previsto.

| Campo | Descrizione | Tipo | Pre-notifica | Notifica | Relazione finale | Riferimento |
| --- | --- | --- | --- | --- | --- | --- |
| `ente` | Soggetto che notifica | TESTO | O | O | O | art. 25 c. 1 |
| `referente` | Referente CSIRT (nome e recapito) | TESTO | O | O | O | Det. ACN 127437/2026 |
| `servizio` | Servizio colpito | TESTO | O | O | O | art. 25 c. 1 |
| `titolo` | Titolo dell'incidente | TESTO | O | O | O | - |
| `descrizione` | Descrizione sintetica | TESTO | O | O | O | art. 25 c. 5 a |
| `dataEvidenza` | Data e ora dell'evidenza | DATA_ORA | O | O | O | Det. ACN 379907/2025 |
| `fattispecie` | Fattispecie (IS-1...IS-4) | FATTISPECIE | O | O | O | Det. ACN 379907/2025, all. 3 |
| `sospettoAttoMalevolo` | Si sospetta un atto illegittimo o malevolo? | SI_NO | O | O | O | art. 25 c. 5 a |
| `impattoTransfrontaliero` | Possibile impatto in altri Stati UE? | SI_NO | O | O | O | art. 25 c. 5 a |
| `gravita` | Gravita' (tassonomia BC:SE) | CODICE_TC BC:SE_* | - | O | O | art. 25 c. 5 b |
| `impatto` | Impatto (tassonomia BC:IM) | LISTA_CODICI_TC BC:IM_* | - | O | O | art. 25 c. 5 b |
| `classificazione` | Classificazione con la tassonomia ACN | LISTA_CODICI_TC | - | O | O | TC-ACN 2.0 |
| `indicatoriCompromissione` | Indicatori di compromissione (IoC) | TESTO | - | F | F | art. 25 c. 5 b (ove disponibili) |
| `descrizioneDettagliata` | Descrizione dettagliata, gravita' e impatto | TESTO | - | - | O | art. 25 c. 5 d 1 |
| `causa` | Tipo di minaccia o causa di fondo (BC:RO) | CODICE_TC BC:RO_* | - | - | O | art. 25 c. 5 d 2 |
| `misureAttenuazione` | Misure di attenuazione adottate e in corso | TESTO | - | - | O | art. 25 c. 5 d 3 |
| `dataRisoluzione` | Data e ora di risoluzione | DATA_ORA | - | - | F | - |
