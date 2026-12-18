# Scenario simulato: ransomware sulla videosorveglianza del Comune di Mediolano

Generato dal test ScenarioMediolanoTest il 18/12/2026 17:03.
Ogni riga e' una chiamata reale alle API dell'applicazione.

| Passo | Utente | Operazione | Risposta | Risultato |
| --- | --- | --- | --- | --- |
| 1 | operatore | Apre il fascicolo: telecamere ferme 95 minuti | 201 | incidente n. 1, significativo, IS-3 (regola R3), scadenze: pre-notifica 2026-12-11T08:40:00, notifica 2026-12-13T08:40:00 |
| 2 | operatore | Acquisisce il log del firewall (E-1) | 201 | E-1, SHA-256 055ade569eafe1178ad17be230362aa1ffdaf56c83f7915e067cdd54f9fe5a9c |
| 3 | operatore | Salva la bozza del documento 1 | 200 | PRE_NOTIFICA versione 2, campi mancanti per l'invio: 0 |
| 4 | operatore | Prova a inviare la pre-notifica | 403 | rifiutato: solo il Referente CSIRT invia |
| 5 | referente | Invia il documento 1 | 200 | PRE_NOTIFICA versione 2 INVIATA, SHA-256 ca6c85d357c2307b96b31b31604d43ec2bb50adf5ad545cae0141e93e469232a |
| 6 | referente | Prova a inviare la notifica senza gravita' e impatto | 422 | rifiutato: mancano i campi obbligatori della notifica |
| 7 | referente | Salva la bozza del documento 2 | 200 | NOTIFICA versione 3, campi mancanti per l'invio: 0 |
| 8 | referente | Invia il documento 2 | 200 | NOTIFICA versione 3 INVIATA, SHA-256 5ac1fd2d7c87daab69156104ab2ecff03d6015e457bbd06f6db0e5f5068d75e6 |
| 9 | referente | Riclassifica: IS-3 -> IS-1 + IS-3 | 200 | qualificazioni nello storico: 3 |
| 10 | operatore | Valutazione penale: da segnalare | 201 | ipotesi: 615-ter c. 3, 635-ter, 635-quater.1 c.p. |
| 11 | referente | Registra la segnalazione alla Procura | 201 | segnalazione registrata |
| 12 | operatore | Consegna E-1 alla Polizia Postale | 200 | impronta al passaggio: integra |
| 13 | referente | Salva la bozza del documento 3 | 200 | RELAZIONE_FINALE versione 4, campi mancanti per l'invio: 0 |
| 14 | referente | Invia il documento 3 | 200 | RELAZIONE_FINALE versione 4 INVIATA, SHA-256 fe922e6995b029979ecc8574b70514a6d70fb2f4504a22b92bc4fcff2dac4433 |
| 15 | operatore | Legge il fascicolo | 200 | stato CHIUSO |
| 16 | operatore | Verifica l'integrita' del documento 1 | 200 | integro |
| 17 | operatore | Verifica l'integrita' del documento 2 | 200 | integro |
| 18 | operatore | Verifica l'integrita' del documento 3 | 200 | integro |

## Registro delle operazioni del fascicolo

| Quando | Utente | Azione | Dettagli |
| --- | --- | --- | --- |
| 2026-12-18T18:03:41.518705 | operatore | APERTURA | Servizio S1, misure {fermo_min=95, telecamere_off_pct=60, durata_min=95}, significativo: [IS-3] |
| 2026-12-18T18:03:41.577241 | operatore | EVIDENZA_ACQUISITA | E-1 firewall.log, SHA-256 055ade569eafe1178ad17be230362aa1ffdaf56c83f7915e067cdd54f9fe5a9c |
| 2026-12-18T18:03:41.599459 | operatore | SALVATAGGIO_BOZZA | PRE_NOTIFICA versione 2 |
| 2026-12-18T18:03:41.611448 | referente | INVIO | PRE_NOTIFICA versione 2, SHA-256 ca6c85d357c2307b96b31b31604d43ec2bb50adf5ad545cae0141e93e469232a |
| 2026-12-18T18:03:41.654029 | referente | SALVATAGGIO_BOZZA | NOTIFICA versione 3 |
| 2026-12-18T18:03:41.679454 | referente | INVIO | NOTIFICA versione 3, SHA-256 5ac1fd2d7c87daab69156104ab2ecff03d6015e457bbd06f6db0e5f5068d75e6 |
| 2026-12-18T18:03:41.700525 | referente | RICLASSIFICAZIONE | [IS-3] -> [IS-1, IS-3]. Motivo: Dai log risultano copiate all'esterno immagini di 12 telecamere |
| 2026-12-18T18:03:41.729874 | operatore | VALUTAZIONE_PENALE | n. 1: DA_SEGNALARE - [art. 615-ter, comma 3, c.p. (sistemi di interesse pubblico), art. 635-ter c.p. (danneggiamento di dati pubblici o di interesse pubblico), art. 635-quater.1 c.p., aggravato (sistemi di interesse pubblico)] |
| 2026-12-18T18:03:41.75108 | referente | SEGNALAZIONE_PG | A Procura della Repubblica di Mediolano, prot. PROT-2026-0042 |
| 2026-12-18T18:03:41.762436 | operatore | PASSAGGIO_CUSTODIA | E-1 da operatore a Polizia Postale, impronta integra |
| 2026-12-18T18:03:41.77574 | referente | SALVATAGGIO_BOZZA | RELAZIONE_FINALE versione 4 |
| 2026-12-18T18:03:41.79424 | referente | INVIO | RELAZIONE_FINALE versione 4, SHA-256 fe922e6995b029979ecc8574b70514a6d70fb2f4504a22b92bc4fcff2dac4433 |
