# Bibliografia e fonti

Solo fonti pubbliche e citabili. Atti di servizio, circolari interne e modelli dell'Arma **non** si usano
né si riproducono: l'esperienza professionale entra nella relazione come competenza personale, non come documento.

Link consultati il 12/12/2026. I link Normattiva usano l'indirizzo URN ufficiale (`uri-res/N2Ls?urn:...`),
stabile nel tempo: se il portale è lento, riprovare o cercare l'atto per estremi.

## 1. Normativa NIS2 e notifica degli incidenti

| Fonte | Uso nel progetto |
| --- | --- |
| [Direttiva (UE) 2022/2555 (NIS2)](https://eur-lex.europa.eu/eli/dir/2022/2555/oj) | Art. 23: obblighi di notifica, preallarme 24 h, notifica 72 h, relazione finale |
| [D.Lgs. 4 settembre 2024, n. 138](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:decreto.legislativo:2024-09-04;138) | Recepimento italiano; art. 25 notifica al CSIRT Italia; allegato III per i Comuni |
| [Reg. di esecuzione (UE) 2024/2690](https://eur-lex.europa.eu/eli/reg_impl/2024/2690/oj) | Soglie di significatività per i fornitori digitali; riferimento per la soglia dei 30 minuti |
| Determinazione ACN n. 379907 del 19/12/2025 | Specifiche di base, allegati 3 e 4: fattispecie IS-1…IS-4 |
| Determinazioni ACN n. 127434/2026 e 127437/2026 | Termini per i nuovi soggetti NIS e Referente CSIRT |
| [Legge 28 giugno 2024, n. 90](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:legge:2024-06-28;90) | Disposizioni in materia di cybersicurezza e reati informatici; obbligo di segnalazione per le PA (art. 1) |
| Determina ACN 9/2/2026, GU n. 39 del 17/02/2026 ([scheda](tassonomia/determina-ACN-2026-02-09.md)) | Tassonomia degli incidenti per la L. 90/2024 (IS-1…IS-3) |
| [La Tassonomia Cyber dell'ACN v2.0](tassonomia/ACN_Tassonomia_Cyber_v2.0_acquisita_2026-12-12.pdf) | Classificazione degli eventi (219 valori) |
| [Portale ACN – NIS](https://www.acn.gov.it/portale/nis) | Pagine ufficiali, FAQ e linee guida NIS |

## 2. Reati informatici (Codice penale, R.D. 19 ottobre 1930, n. 1398)

| Articolo | Fattispecie | Collegamento con l'app (RF9) |
| --- | --- | --- |
| [Art. 615-ter](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art615ter) | Accesso abusivo a un sistema informatico o telematico | IS-4, accessi non autorizzati |
| [Art. 615-quater](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art615quater) | Detenzione e diffusione abusiva di codici di accesso | Credenziali sottratte, phishing |
| [Art. 617-quater](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art617quater) | Intercettazione, impedimento o interruzione illecita di comunicazioni informatiche | IS-3, interruzione dei servizi |
| [Art. 635-bis](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art635bis) | Danneggiamento di informazioni, dati e programmi informatici | IS-2, perdita di integrità |
| [Art. 635-ter](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art635ter) | Danneggiamento di informazioni, dati e programmi pubblici o di interesse pubblico | Caso del Comune (ente pubblico) |
| [Art. 635-quinquies](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art635quinquies) | Danneggiamento di sistemi informatici o telematici di pubblico interesse | Videosorveglianza, servizi demografici |
| [Art. 640-ter](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art640ter) | Frode informatica | Manipolazione di pagamenti e verbali |
| [Art. 629](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:regio.decreto:1930-10-19;1398~art629) | Estorsione (anche mediante condotte informatiche, dopo la L. 90/2024) | Ransomware |

Le pene di diversi articoli sono state aggiornate dalla L. 90/2024: citare sempre il testo vigente su Normattiva.

## 3. Prova digitale e catena di custodia

| Fonte | Uso nel progetto (RF10) |
| --- | --- |
| [Legge 18 marzo 2008, n. 48](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:legge:2008-03-18;48) | Ratifica della Convenzione di Budapest; introduce nel c.p.p. l'obbligo di misure tecniche che assicurino la conservazione dei dati originali e ne impediscano l'alterazione |
| [Codice di procedura penale, D.P.R. 22 settembre 1988, n. 447](https://www.normattiva.it/uri-res/N2Ls?urn:nir:stato:decreto.del.presidente.della.repubblica:1988-09-22;447) | Artt. 244, 247, 254-bis, 352, 354 come modificati dalla L. 48/2008: ispezioni, perquisizioni, sequestri e accertamenti urgenti su dati informatici |
| [Convenzione del Consiglio d'Europa sulla criminalità informatica (Budapest, 2001)](https://www.coe.int/en/web/cybercrime/the-budapest-convention) | Quadro internazionale |
| [ISO/IEC 27037:2012](https://www.iso.org/standard/44381.html) | Identificazione, raccolta, acquisizione e conservazione della prova digitale (norma a pagamento: citare titolo e principi, non il testo) |
| [NIST SP 800-86, Guide to Integrating Forensic Techniques into Incident Response](https://csrc.nist.gov/pubs/sp/800/86/final) | Forensics nella gestione degli incidenti, gratuito |
| [NIST SP 800-61 Rev. 3, Incident Response Recommendations](https://csrc.nist.gov/pubs/sp/800/61/r3/final) | Ciclo di gestione degli incidenti |

## 4. Protezione dei dati e intelligenza artificiale

| Fonte | Uso nel progetto |
| --- | --- |
| [Regolamento (UE) 2016/679 (GDPR)](https://eur-lex.europa.eu/eli/reg/2016/679/oj) | Artt. 33-34: notifica dei data breach al Garante, parallela a quella NIS per IS-1 |
| [Regolamento (UE) 2024/1689 (AI Act)](https://eur-lex.europa.eu/eli/reg/2024/1689/oj) | Supervisione umana, base di RF11 (art. 14) |
| [Garante privacy – Videosorveglianza](https://www.garanteprivacy.it/temi/videosorveglianza) | Servizio S1 e tempi di conservazione delle immagini |

## 5. Enti e servizi di riferimento

| Fonte | Uso nel progetto |
| --- | --- |
| [CSIRT Italia](https://www.csirt.gov.it) | Destinatario delle notifiche, bollettini |
| [Polizia Postale – Commissariato di PS online](https://www.commissariatodips.it) | Canale pubblico di segnalazione dei reati informatici |
| [ENISA – Reference Incident Classification Taxonomy](https://www.enisa.europa.eu/publications/reference-incident-classification-taxonomy) | Una delle basi della TC-ACN |

## Reati informatici (RF9)

- Legge 28 giugno 2024, n. 90, "Disposizioni in materia di rafforzamento della cybersicurezza nazionale e di reati informatici" (modifica gli artt. 615-ter, 617-quater, 635-bis, 635-ter, 635-quater, 635-quinquies c.p. e introduce l'art. 635-quater.1). Sintesi consultata: [diritto.it, Legge Cybersicurezza: modifiche al Codice penale](https://www.diritto.it/legge-cybersicurezza-modifiche-codice-penale/) (consultato il 18/12/2026).
- Codice di procedura penale, art. 331 (denuncia da parte di pubblici ufficiali e incaricati di pubblico servizio).
