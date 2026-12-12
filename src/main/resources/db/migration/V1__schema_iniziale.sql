-- Prima migrazione Flyway: tabella di servizio per verificare l'avvio.
-- Le tabelle del modello (incidenti, documenti, tassonomia) arrivano nella fase di progettazione.
CREATE TABLE info_versione (
    id          INTEGER PRIMARY KEY,
    descrizione VARCHAR(200) NOT NULL
);

INSERT INTO info_versione (id, descrizione) VALUES (1, 'Schema iniziale');
