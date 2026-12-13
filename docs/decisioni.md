# Registro delle decisioni

Per ogni scelta: alternative valutate, scelta finale e motivazione. La traccia ne chiede almeno tre.

## DEC-1 Interfaccia web: HTML + JavaScript che usa le API REST

- **Alternative scartate**
  - *Thymeleaf* (pagine generate dal server): più semplice, ma la traccia chiede un backend REST e con Thymeleaf le API diventerebbero un doppione.
  - *React o Angular*: separazione netta, ma richiedono un secondo progetto, Node.js e un'altra build: troppo per i tempi del project work.
- **Scelta**: pagine HTML statiche con JavaScript semplice (`fetch`), servite dalla stessa applicazione.
- **Motivo**: un solo progetto e una sola build, backend REST puro e riusabile (anche da altri sistemi).

## DEC-2 Database relazionale (H2 / PostgreSQL) con JPA e Flyway

- **Alternative scartate**
  - *Database NoSQL a documenti (es. MongoDB)*: comodo per salvare i documenti come JSON, ma non garantisce chiavi esterne verso la tassonomia, cioè il vincolo che la traccia chiede.
  - *Schema creato da Hibernate (`ddl-auto=update`)*: veloce, ma lo schema non è versionato né riproducibile e la tassonomia non si caricherebbe come dati.
- **Scelta**: RDBMS con migrazioni Flyway versionate; H2 in sviluppo, PostgreSQL in produzione.
- **Motivo**: integrità referenziale, storico delle modifiche allo schema, tassonomia aggiornabile con una nuova migrazione.

## DEC-3 Soglie di significatività come dati

- **Alternative scartate**
  - *Soglie scritte nel codice Java (`if fermo > 30`)*: semplice, ma ogni cambio richiede di modificare e ricompilare il programma.
  - *Motore di regole esterno (es. Drools)*: potente ma pesante e difficile da spiegare.
- **Scelta**: tabella `regola_soglia` (parametro, operatore, valore) e un piccolo motore di valutazione nel service.
- **Motivo**: le soglie si cambiano senza toccare il codice e si possono mostrare in relazione così come sono nel database.

## DEC-4 Documenti inviati immutabili con versioni e SHA-256

- **Alternative scartate**
  - *Sovrascrivere il documento a ogni modifica*: perde la prova di cosa è stato inviato.
  - *Firma digitale qualificata*: massima garanzia, ma richiede certificati e servizi esterni.
- **Scelta**: ogni salvataggio crea una versione; all'invio la versione viene congelata e se ne calcola l'impronta SHA-256.
- **Motivo**: soddisfa il requisito di immutabilità e tracciabilità della traccia con strumenti standard.

## DEC-5 Assistente IA facoltativo e con conferma umana

- **Alternative scartate**
  - *Classificazione automatica senza conferma*: contraria al principio di supervisione umana (AI Act, art. 14) e rischiosa per un atto con valore legale.
  - *Nessuna IA*: più semplice, ma rinuncia a un aiuto utile sotto pressione nelle prime 24 ore.
- **Scelta**: l'IA propone, l'operatore conferma o corregge; testo pseudonimizzato prima dell'invio; l'app funziona anche senza IA.
- **Motivo**: aiuto concreto senza delegare la decisione e senza esporre dati personali.
