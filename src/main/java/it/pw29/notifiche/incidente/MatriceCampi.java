package it.pw29.notifiche.incidente;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static it.pw29.notifiche.incidente.CampoDocumento.Tipo.*;
import static it.pw29.notifiche.incidente.Documento.Tipo.*;

/**
 * La matrice dei campi: per ognuno dei tre adempimenti, quali campi sono obbligatori.
 * E' l'unica fonte: la validazione, la pagina web e il file docs/matrice-campi.md
 * vengono tutti da qui, cosi' non possono andare fuori sincronia.
 *
 * Fonte dei contenuti: D.Lgs. 138/2024, art. 25, comma 5 (contenuto di pre-notifica, notifica
 * e relazione finale); Det. ACN 127437/2026 per il Referente CSIRT.
 */
public final class MatriceCampi {

    private static final Set<Documento.Tipo> TUTTI = EnumSet.allOf(Documento.Tipo.class);
    private static final Set<Documento.Tipo> DA_NOTIFICA = EnumSet.of(NOTIFICA, RELAZIONE_FINALE);
    private static final Set<Documento.Tipo> SOLO_FINALE = EnumSet.of(RELAZIONE_FINALE);
    private static final Set<Documento.Tipo> NESSUNO = EnumSet.noneOf(Documento.Tipo.class);

    public static final List<CampoDocumento> CAMPI = List.of(
            new CampoDocumento("ente", "Soggetto che notifica", TESTO, "", TUTTI, NESSUNO, "art. 25 c. 1"),
            new CampoDocumento("referente", "Referente CSIRT (nome e recapito)", TESTO, "", TUTTI, NESSUNO,
                    "Det. ACN 127437/2026"),
            new CampoDocumento("servizio", "Servizio colpito", TESTO, "", TUTTI, NESSUNO, "art. 25 c. 1"),
            new CampoDocumento("titolo", "Titolo dell'incidente", TESTO, "", TUTTI, NESSUNO, "-"),
            new CampoDocumento("descrizione", "Descrizione sintetica", TESTO, "", TUTTI, NESSUNO, "art. 25 c. 5 a"),
            new CampoDocumento("dataEvidenza", "Data e ora dell'evidenza", DATA_ORA, "", TUTTI, NESSUNO,
                    "Det. ACN 379907/2025"),
            new CampoDocumento("fattispecie", "Fattispecie (IS-1...IS-4)", FATTISPECIE, "", TUTTI, NESSUNO,
                    "Det. ACN 379907/2025, all. 3"),
            new CampoDocumento("sospettoAttoMalevolo", "Si sospetta un atto illegittimo o malevolo?", SI_NO, "",
                    TUTTI, NESSUNO, "art. 25 c. 5 a"),
            new CampoDocumento("impattoTransfrontaliero", "Possibile impatto in altri Stati UE?", SI_NO, "",
                    TUTTI, NESSUNO, "art. 25 c. 5 a"),
            new CampoDocumento("gravita", "Gravita' (tassonomia BC:SE)", CODICE_TC, "BC:SE_", DA_NOTIFICA, NESSUNO,
                    "art. 25 c. 5 b"),
            new CampoDocumento("impatto", "Impatto (tassonomia BC:IM)", LISTA_CODICI_TC, "BC:IM_", DA_NOTIFICA,
                    NESSUNO, "art. 25 c. 5 b"),
            new CampoDocumento("classificazione", "Classificazione con la tassonomia ACN", LISTA_CODICI_TC, "",
                    DA_NOTIFICA, NESSUNO, "TC-ACN 2.0"),
            new CampoDocumento("indicatoriCompromissione", "Indicatori di compromissione (IoC)", TESTO, "",
                    NESSUNO, DA_NOTIFICA, "art. 25 c. 5 b (ove disponibili)"),
            new CampoDocumento("descrizioneDettagliata", "Descrizione dettagliata, gravita' e impatto", TESTO, "",
                    SOLO_FINALE, NESSUNO, "art. 25 c. 5 d 1"),
            new CampoDocumento("causa", "Tipo di minaccia o causa di fondo (BC:RO)", CODICE_TC, "BC:RO_",
                    SOLO_FINALE, NESSUNO, "art. 25 c. 5 d 2"),
            new CampoDocumento("misureAttenuazione", "Misure di attenuazione adottate e in corso", TESTO, "",
                    SOLO_FINALE, NESSUNO, "art. 25 c. 5 d 3"),
            new CampoDocumento("dataRisoluzione", "Data e ora di risoluzione", DATA_ORA, "",
                    NESSUNO, SOLO_FINALE, "-"));

    private MatriceCampi() {
    }

    public static List<CampoDocumento> campiPer(Documento.Tipo tipo) {
        return CAMPI.stream().filter(c -> c.previsto(tipo)).toList();
    }

    /** La matrice in formato Markdown, come compare in docs/matrice-campi.md. */
    public static String markdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Matrice dei campi per adempimento\n\n")
          .append("File generato dal codice (classe MatriceCampi): non modificarlo a mano.\n")
          .append("O = obbligatorio, F = facoltativo, - = non previsto.\n\n")
          .append("| Campo | Descrizione | Tipo | Pre-notifica | Notifica | Relazione finale | Riferimento |\n")
          .append("| --- | --- | --- | --- | --- | --- | --- |\n");
        for (CampoDocumento c : CAMPI) {
            sb.append("| `").append(c.nome()).append("` | ").append(c.etichetta()).append(" | ")
              .append(c.tipo()).append(c.prefissoTc().isEmpty() ? "" : " " + c.prefissoTc() + "*")
              .append(" | ").append(cella(c, PRE_NOTIFICA)).append(" | ").append(cella(c, NOTIFICA))
              .append(" | ").append(cella(c, RELAZIONE_FINALE)).append(" | ").append(c.riferimento()).append(" |\n");
        }
        return sb.toString();
    }

    private static String cella(CampoDocumento c, Documento.Tipo t) {
        return c.obbligatorio(t) ? "O" : c.previsto(t) ? "F" : "-";
    }
}
