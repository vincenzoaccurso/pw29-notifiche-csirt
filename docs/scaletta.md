# Scaletta del project work PW 29

Consegna: **15/02/2027**. Stima totale circa 93 ore. [x] = fatto.

## F1 Requisiti e tassonomia (entro 22/12) – stima 10 h
- [x] Scelta della traccia e del contesto: Comune di Mediolano, tre servizi critici della polizia locale
- [x] Documento dei requisiti: soglie R1-R6, requisiti RF1-RF11, piano delle fasi
- [x] Ambiente: GitHub, IntelliJ, JDK 21, scheletro Spring Boot avviato sul PC
- [x] Tassonomia ACN v2.0 nel database (219 valori) con query di conteggio e test
- [x] Tabella delle discrepanze (D1-D12) e scheda della Determina ACN 9/2/2026
- [x] Bibliografia pubblica
- [ ] Rilettura finale del documento dei requisiti

## F2 Progettazione (entro 5/1) – stima 10 h
- [x] Ripasso SQL (SELECT, JOIN, GROUP BY, NULL, vincoli)
- [x] Ripasso JPA: entità, relazioni, repository
- [x] Modello dei dati: entità Incidente, Documento (pre-notifica, notifica, relazione finale), Versione documento, Classificazione, Riclassificazione, Evidenza, Utente, Regola di soglia
- [x] Diagramma ER e dizionario dei dati (coerenti con il DDL)
- [x] Diagramma dell'architettura (controller / service / repository, frontend)
- [x] Registro delle decisioni: almeno 3 alternative scartate (es. Thymeleaf vs frontend JS, H2/PostgreSQL vs NoSQL, regole nel codice vs regole a dati)
- [x] Matrice dei campi obbligatori per adempimento (bozza)

## F3 Sviluppo base (entro 20/1) – stima 25 h
- [x] Migrazioni Flyway per tutte le tabelle del modello
- [x] Regole di soglia salvate come dati e motore di valutazione (RF1)
- [x] Ciclo di vita dell'incidente e dei tre documenti, bozze e riuso dei dati (RF2)
- [x] Scadenze 24 h / 72 h / 1 mese dall'evidenza con avvisi (RF3)
- [x] Classificazione vincolata alla tassonomia (RF4)
- [x] Validazione differenziata e matrice generata dal codice (RF5)
- [x] Login e ruoli (Referente CSIRT, operatore, amministratore) e registro di audit
- [x] Interfaccia web per la compilazione guidata (modulo generato dalla matrice dei campi)

## F4 Sviluppo avanzato (entro 31/1) – stima 20 h
- [x] Invio: documento immutabile con versione e hash SHA-256 (RF6)
- [x] Riclassificazione dopo la notifica delle 72 ore (RF7)
- [x] Export PDF e JSON dei tre documenti (RF8)
- [x] Valutazione della rilevanza penale e traccia della segnalazione (RF9)
- [x] Registro delle evidenze con catena di custodia (RF10)
- [x] Assistente IA con conferma umana e pseudonimizzazione (RF11): motore locale attivo, motore Claude predisposto (si accende con ANTHROPIC_API_KEY)

## F5 Test e scenario (1-5/2) – stima 8 h
- [x] Test di soglia: 31 minuti attiva la notifica, 30 no
- [x] Test di rifiuto di un documento incompleto per ciascuno dei tre adempimenti
- [x] Test della riclassificazione (documenti inviati immutati)
- [x] Scenario simulato completo sul Comune di Mediolano, con traccia di esecuzione e identificativi di versione
- [ ] Istruzioni di avvio e build riproducibile verificate da zero

## F6 Relazione e consegna (1-12/2) – stima 20 h
- [ ] Verso il 10/2: ricontrollare sul sito ACN la tassonomia vigente e la Determina in Gazzetta
- [ ] Parte prima: conoscenze usate (esami ed esperienza nell'Arma), fasi e tempi dal registro ore, risorse e strumenti (dichiarando l'uso dell'IA)
- [ ] Parte seconda: obiettivi, contestualizzazione (normativa e Mediolano), aspetti progettuali, campi di applicazione, valutazione dei risultati (punti di forza e limiti)
- [ ] Allegati: tassonomia con data di acquisizione, tabella delle discrepanze, conteggio, matrice dei campi, ER, screenshot, link al repository
- [ ] Revisione: 6.000-10.000 parole, impaginazione sul template Pegaso, export PDF
- [ ] Codice consultabile dalla commissione: link ad accesso libero (repository reso pubblico, oppure archivio zip su Google Drive/OneDrive con link aperto), da inserire nella relazione
- [ ] Dichiarazione di autenticità compilata, firmata, in PDF
- [ ] Margine 13-15/2 e caricamento sulla piattaforma, rispettando i requisiti Pegaso:
  - solo PDF, massimo 20 MB per file
  - nome del file Cognome_Nome_Matricola.pdf (senza spazi né caratteri speciali)
  - template della Commissione senza modifiche a margini, font, interlinea o formattazione
  - nessun frontespizio
  - materiali extra non incorporabili (es. slide) tramite link cloud ad accesso libero
  - al termine, controllare nell'area riservata che i file risultino caricati
