-- Caso di studio: Comune di Mediolano (ente fittizio), servizi critici, fattispecie e regole R1-R6.

INSERT INTO ente (nome, tipo_soggetto) VALUES ('Comune di Mediolano', 'IMPORTANTE');

INSERT INTO servizio_critico (ente_id, codice, nome, descrizione) VALUES
 ((SELECT id FROM ente WHERE nome = 'Comune di Mediolano'), 'S1', 'Videosorveglianza urbana',
  'Circa 2.000 telecamere, centrale operativa della polizia locale, accesso condiviso con le forze di polizia. Disponibile 24 ore su 24.'),
 ((SELECT id FROM ente WHERE nome = 'Comune di Mediolano'), 'S2', 'ZTL e sanzioni',
  'Varchi con lettura targhe, verbali, pagamenti pagoPA. Piattaforma disponibile 7-20 nei feriali; varchi attivi 24 ore su 24.'),
 ((SELECT id FROM ente WHERE nome = 'Comune di Mediolano'), 'S3', 'Servizi demografici online',
  'Certificati e cambi di residenza collegati ad ANPR. Disponibilita'' attesa 99,5% su base mensile.');

INSERT INTO fattispecie (codice, descrizione, solo_essenziali, fonte) VALUES
 ('IS-1', 'Perdita di riservatezza, verso l''esterno, di dati digitali di proprieta'' o sotto il controllo del soggetto', FALSE, 'Det. ACN 379907/2025, all. 3; Det. ACN 9/2/2026'),
 ('IS-2', 'Perdita di integrita'', con impatto verso l''esterno, di dati digitali di proprieta'' o sotto il controllo del soggetto', FALSE, 'Det. ACN 379907/2025, all. 3; Det. ACN 9/2/2026'),
 ('IS-3', 'Violazione dei livelli di servizio attesi dei servizi o delle attivita'' del soggetto', FALSE, 'Det. ACN 379907/2025, all. 3; Det. ACN 9/2/2026'),
 ('IS-4', 'Accesso non autorizzato o con abuso dei privilegi concessi a dati digitali del soggetto', TRUE, 'Det. ACN 379907/2025, all. 4');

INSERT INTO regola_soglia (codice, fattispecie_codice, servizio_id, descrizione, motivazione) VALUES
 ('R1', 'IS-1', NULL, 'Perdita di riservatezza confermata, dati esposti all''esterno, almeno un record coinvolto',
  'La norma chiede la sola evidenza: immagini e targhe sono dati personali'),
 ('R2', 'IS-2', NULL, 'Dati alterati e almeno un verbale o certificato emesso con dati alterati',
  'Un dato errato arrivato al cittadino e'' un impatto esterno'),
 ('R3', 'IS-3', (SELECT s.id FROM servizio_critico s WHERE s.codice = 'S1'),
  'Sistema fermo oltre 30 minuti, oppure almeno il 25% delle telecamere spente per oltre 2 ore',
  '30 minuti: soglia UE per servizi continui (Reg. UE 2024/2690, art. 5); 2 ore: messa in sicurezza nei capitolati di videosorveglianza'),
 ('R4', 'IS-3', (SELECT s.id FROM servizio_critico s WHERE s.codice = 'S2'),
  'Piattaforma verbali o pagamenti ferma oltre 4 ore in fascia 7-20, oppure varchi che non registrano oltre 1 ora',
  'Transiti non registrati = accertamenti persi'),
 ('R5', 'IS-3', (SELECT s.id FROM servizio_critico s WHERE s.codice = 'S3'),
  'Servizio fermo oltre 2 ore in fascia 8-18, oppure indisponibilita'' oltre 3,6 ore nel mese',
  '3,6 ore = 0,5% di 720 ore, cioe'' il 99,5% dichiarato'),
 ('R6', 'IS-4', NULL, 'Accesso non autorizzato o abuso di privilegi confermato',
  'IS-4 vale solo per i soggetti essenziali');

INSERT INTO condizione_soglia (regola_id, gruppo, parametro, operatore, valore) VALUES
 ((SELECT id FROM regola_soglia WHERE codice = 'R1'), 1, 'perdita_riservatezza', '=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R1'), 1, 'esposizione_esterna', '=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R1'), 1, 'record_coinvolti', '>=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R2'), 1, 'dati_alterati', '=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R2'), 1, 'documenti_alterati_emessi', '>=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R3'), 1, 'fermo_min', '>', 30),
 ((SELECT id FROM regola_soglia WHERE codice = 'R3'), 2, 'telecamere_off_pct', '>=', 25),
 ((SELECT id FROM regola_soglia WHERE codice = 'R3'), 2, 'durata_min', '>', 120),
 ((SELECT id FROM regola_soglia WHERE codice = 'R4'), 1, 'piattaforma_ferma_min', '>', 240),
 ((SELECT id FROM regola_soglia WHERE codice = 'R4'), 1, 'in_fascia_servizio', '=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R4'), 2, 'varchi_fermi_min', '>', 60),
 ((SELECT id FROM regola_soglia WHERE codice = 'R5'), 1, 'fermo_min', '>', 120),
 ((SELECT id FROM regola_soglia WHERE codice = 'R5'), 1, 'in_fascia_servizio', '=', 1),
 ((SELECT id FROM regola_soglia WHERE codice = 'R5'), 2, 'indisp_mese_min', '>', 216),
 ((SELECT id FROM regola_soglia WHERE codice = 'R6'), 1, 'accesso_non_autorizzato', '=', 1);
