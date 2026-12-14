# Guida di studio F3: il fascicolo dell'incidente

Questa parte l'ha scritta Claude in autonomia (14/12/2026), su richiesta di vincenzo.
Va studiata **un passo alla volta**: ogni passo dice cos'è, un esempio, cosa fare e una domanda di verifica.
Alla fine vincenzo deve saper spiegare ogni parte con parole sue (l'uso dell'IA va dichiarato nella relazione).

---

## Passo 1. L'idea: il fascicolo

**Cos'è.** Quando succede qualcosa di serio si apre un fascicolo: dentro c'è il fatto, le misure prese,
la qualificazione e gli atti da mandare entro certe scadenze.

**Esempio.** In caserma, da una denuncia nasce una pratica con dentro gli atti per la Procura, ognuno con i suoi tempi.
Qui il "fatto" è un guasto o un attacco ai servizi del Comune. Gli "atti" sono i tre documenti per il CSIRT Italia:
pre-notifica (entro 24 h), notifica (entro 72 h) e relazione finale (entro un mese dalla notifica).

**Cosa fare.** In IntelliJ: menu **Git → Pull**, poi il quadrato rosso (stop) e il triangolo verde ▶ (avvio).
Aprire nel browser `http://localhost:8080/incidenti.html`.

**Domanda.** Da quale momento partono le 24 e le 72 ore? (Risposta: dall'**evidenza** dell'incidente.)

## Passo 2. Provare: sotto soglia e sopra soglia

**Cosa fare.** Registrare due eventi sul servizio S1:
1. `fermo_min` = 30: il risultato è "significativo: no", senza documenti (resta solo nel registro interno).
2. `fermo_min` = 31: il risultato è "significativo: SÌ", con la qualificazione IS-3 e i tre documenti con le scadenze.

**Perché.** È la regola R3 che abbiamo già visto con SogliaTest: oltre 30 minuti di fermo si notifica.
Ora la regola non viene più solo provata, ma usata davvero per aprire il fascicolo.

## Passo 3. Le tabelle (file `V6__schema_incidente_documenti.sql`)

**Cos'è.** Sono cinque nuove tabelle, ognuna è un "cassetto" del fascicolo:

| Tabella | Cosa contiene | Esempio |
| --- | --- | --- |
| `incidente` | il fatto | "Telecamere offline", servizio S1, evidenza 10/12 ore 9:00 |
| `misura_incidente` | i numeri rilevati | `fermo_min = 31` |
| `qualificazione` | la fattispecie (IS-1...IS-4) | IS-3 per la regola R3 |
| `documento` | i tre adempimenti, con la scadenza | pre-notifica, scade 11/12 ore 9:00 |
| `versione_documento` | ogni salvataggio di un documento | versione 1, versione 2... |

**Cosa fare.** Aprire la console H2 (`/h2-console`) dopo aver registrato l'evento da 31 minuti e provare:
```sql
SELECT d.tipo, d.scadenza, COUNT(v.id) AS versioni
FROM documento d LEFT JOIN versione_documento v ON v.documento_id = d.id
GROUP BY d.id, d.tipo, d.scadenza;
```

**Domanda.** Perché la scadenza della relazione finale è vuota (NULL)? (Perché dipende dall'invio della notifica, che ancora non c'è.)

## Passo 4. Le classi Java (cartella `incidente`)

**Cos'è.** Ogni tabella ha la sua classe: `Incidente`, `MisuraIncidente`, `Qualificazione`, `Documento`, `VersioneDocumento`.
È la stessa idea di JPA che abbiamo già visto con la tassonomia.

**La novità è `@OneToMany`.** Vuol dire "uno ha tanti": un incidente ha tante misure e tanti documenti,
come una cartella che contiene tanti fogli. Con `cascade = CascadeType.ALL`, quando salvo la cartella
si salvano anche i fogli che contiene.

**Cosa fare.** Aprire `Incidente.java` e trovare le tre liste `misure`, `qualificazioni` e `documenti`.

## Passo 5. Le scadenze (file `Scadenze.java`)

**Cos'è.** È una classe piccola con tre metodi: pre-notifica = evidenza + 24 ore, notifica = evidenza + 72 ore,
relazione finale = invio della notifica + 1 mese. I numeri stanno in costanti con il nome della norma vicino:
se la norma cambia, si cambia in un solo punto.

**Esercizio.** Scrivere sul foglio: con un'evidenza il 10/12 alle 9:00, quando scadono la pre-notifica e la notifica?
Poi controllare con la pagina web.

## Passo 6. Il cervello: `IncidenteService.apri(...)`

Il metodo si legge come una procedura, in sei punti:
1. trova l'ente e il servizio (se il servizio non esiste, dà errore);
2. rifiuta una data di evidenza nel futuro;
3. crea l'incidente e le sue misure;
4. chiede al `ValutazioneService` (le regole R1-R6) se l'incidente è significativo;
5. se lo è, aggiunge la qualificazione e i tre documenti con le scadenze;
6. salva tutto in un colpo solo.

**Perché `@Transactional`.** O si salva tutto o niente: non deve mai restare un incidente senza i suoi documenti.
È come un verbale: o è completo e firmato, o non vale.

## Passo 7. Le bozze a versioni (`DocumentoService`, `Documento.nuovaVersione`)

**Cos'è.** Ogni documento nasce già **precompilato** con i dati dell'incidente (ente, servizio, titolo, data, IS),
così l'operatore non riscrive tre volte le stesse cose. Ogni "Salva" **non cancella** il testo precedente,
ma aggiunge una nuova versione.

**Esempio.** È come il brogliaccio: non si cancella, si aggiunge una riga. Così si può sempre dimostrare
cosa c'era scritto e quando. Più avanti (F4) un documento inviato diventerà del tutto immodificabile, con un'impronta SHA-256.

**Cosa fare.** Nella pagina: **Apri bozza**, cambiare una parola, **Salva nuova versione**. Il numero delle versioni sale a 2.

## Passo 8. Gli errori (`GestoreErrori.java`)

**Cos'è.** Se mancano dati o sono sbagliati, il server risponde con un errore chiaro in italiano invece di "bloccarsi".
- 400 = hai mandato dati sbagliati (es. manca il titolo, servizio "S9" inesistente)
- 404 = non esiste (es. incidente n. 999)
- 409 = operazione non permessa (es. modificare un documento già inviato)

**Cosa fare.** Nella pagina provare a registrare un evento senza titolo, oppure con una data futura, e leggere il messaggio.

## Passo 9. La pagina web (`incidenti.html`)

**Cos'è.** È HTML (il modulo e le tabelle) più JavaScript che chiama le API con `fetch`, come in `index.html`, ma più grande.
**Una cosa importante:** i campi delle misure **non sono scritti nella pagina**, ma arrivano da `/api/servizi`,
che li legge dalle regole nel database. Se si aggiunge una regola, il modulo si aggiorna da solo (decisione DEC-3, regole come dati).

**Domanda.** Perché per S1 non compare `accesso_non_autorizzato`? (Perché serve solo alla regola R6, cioè IS-4,
che vale solo per i soggetti essenziali, mentre Mediolano è un soggetto importante.)

## Passo 10. I test

**Cosa fare.** Tasto destro sulla cartella `src/test/java` → **Run 'All Tests'**. Devono essere tutti verdi (17).
- `IncidenteServiceTest`: 31 minuti apre i 3 documenti con le scadenze giuste, 30 no; data futura rifiutata; versioni delle bozze.
- `IncidenteApiTest`: le stesse cose viste "da fuori", come le vede la pagina web (risposte 201 e 400).

**Esercizio fatto da te.** In `IncidenteApiTest` copiare il primo test e cambiarlo per `fermo_min` = 30:
deve rispondere `significativo` = false e `documenti.length()` = 0.

---

## Domande da saper fare a voce (preparazione alla discussione)

1. Cosa contiene il fascicolo di un incidente e perché ci sono tre documenti?
2. Da quando si contano le 24 e le 72 ore? E la relazione finale?
3. Perché le versioni non si sovrascrivono?
4. Cosa succede se il fermo è di 30 minuti invece che di 31?
5. Perché i campi del modulo arrivano dal database e non sono scritti nella pagina?

## Limiti noti (da dire nella relazione)

- Le date sono in ora italiana senza fuso orario esplicito: va bene per un solo Comune, ma non per enti in fusi diversi.
- I documenti sono bozze in JSON libero: i campi obbligatori di ogni adempimento e l'invio con l'impronta arrivano in F4 (RF5, RF6).
- Non c'è ancora il login: chiunque apra la pagina può registrare un incidente.
