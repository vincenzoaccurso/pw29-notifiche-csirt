package it.pw29.notifiche.documentazione;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Genera il diagramma ER e il dizionario dei dati LEGGENDOLI DAL DATABASE creato dalle migrazioni Flyway.
 * Cosi' la documentazione coincide per forza con il DDL (lo chiede la traccia).
 * Se le migrazioni cambiano, il test fallisce finche' non si rigenera il file:
 *   ./mvnw test -Dtest=DizionarioDatiTest -DaggiornaDizionario=true
 */
@SpringBootTest
class DizionarioDatiTest {

    /** Una riga di spiegazione per ogni tabella (le colonne si leggono dal database). */
    private static final Map<String, String> DESCRIZIONI = Map.ofEntries(
            Map.entry("info_versione", "Versione dell'applicazione (prova di avvio)"),
            Map.entry("tc_versione", "Versioni della Tassonomia Cyber ACN caricate, con data di acquisizione"),
            Map.entry("tc_macrocategoria", "Macrocategorie della tassonomia (BC, TT, TA, AC)"),
            Map.entry("tc_predicato", "Predicati della tassonomia (es. BC:IM Impact)"),
            Map.entry("tc_sotto_predicato", "Sotto-predicati (solo per Involved Asset)"),
            Map.entry("tc_valore", "Valori della tassonomia (219 nella versione 2.0)"),
            Map.entry("ente", "Il soggetto NIS (Comune di Mediolano), essenziale o importante"),
            Map.entry("servizio_critico", "Servizi critici dell'ente (S1, S2, S3)"),
            Map.entry("fattispecie", "Fattispecie di incidente significativo IS-1 ... IS-4"),
            Map.entry("regola_soglia", "Regole di significativita' R1-R6, salvate come dati"),
            Map.entry("condizione_soglia", "Condizioni delle regole: gruppi in OR, condizioni dello stesso gruppo in AND"),
            Map.entry("incidente", "Il fascicolo dell'incidente"),
            Map.entry("misura_incidente", "Valori rilevati sull'incidente (es. fermo_min)"),
            Map.entry("qualificazione", "Storico delle qualificazioni IS-x (la riclassificazione aggiunge righe)"),
            Map.entry("documento", "I tre adempimenti verso il CSIRT Italia, con stato e scadenza"),
            Map.entry("versione_documento", "Versioni del contenuto; quella inviata ha data e impronta SHA-256"),
            Map.entry("audit_log", "Registro delle operazioni: chi, cosa, quando"),
            Map.entry("valutazione_penale", "Valutazioni della rilevanza penale (storico)"),
            Map.entry("segnalazione_pg", "Estremi della segnalazione all'autorita'"),
            Map.entry("evidenza", "Evidenze digitali con impronta SHA-256"),
            Map.entry("passaggio_custodia", "Catena di custodia delle evidenze"));

    @Autowired
    private DataSource dataSource;

    @Test
    void ilDizionarioDeiDatiCoincideConIlDatabase() throws Exception {
        String generato = genera();
        Path file = Path.of("docs/dizionario-dati.md");
        if (Boolean.getBoolean("aggiornaDizionario")) {
            Files.writeString(file, generato);
        }
        assertEquals(generato, Files.readString(file),
                "Rigenerare con: ./mvnw test -Dtest=DizionarioDatiTest -DaggiornaDizionario=true");
    }

    private String genera() throws Exception {
        try (Connection c = dataSource.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            List<String> tabelle = new ArrayList<>();
            try (ResultSet rs = md.getTables(null, "public", "%", new String[]{"TABLE", "BASE TABLE"})) {
                while (rs.next()) {
                    String t = rs.getString("TABLE_NAME");
                    if (!t.startsWith("flyway")) tabelle.add(t);
                }
            }
            Collections.sort(tabelle);

            StringBuilder er = new StringBuilder("```mermaid\nerDiagram\n");
            StringBuilder diz = new StringBuilder();
            for (String t : tabelle) {
                Set<String> pk = new HashSet<>();
                try (ResultSet rs = md.getPrimaryKeys(null, "public", t)) {
                    while (rs.next()) pk.add(rs.getString("COLUMN_NAME"));
                }
                Map<String, String> fk = new TreeMap<>();
                try (ResultSet rs = md.getImportedKeys(null, "public", t)) {
                    while (rs.next()) {
                        fk.put(rs.getString("FKCOLUMN_NAME"), rs.getString("PKTABLE_NAME"));
                    }
                }
                fk.forEach((col, rif) -> er.append("    ").append(rif.toUpperCase()).append(" ||--o{ ")
                        .append(t.toUpperCase()).append(" : \"").append(col).append("\"\n"));

                diz.append("### ").append(t).append("\n\n").append(DESCRIZIONI.getOrDefault(t, "")).append("\n\n")
                   .append("| Colonna | Tipo | Obbligatoria | Chiave |\n| --- | --- | --- | --- |\n");
                er.append("    ").append(t.toUpperCase()).append(" {\n");
                try (ResultSet rs = md.getColumns(null, "public", t, "%")) {
                    while (rs.next()) {
                        String col = rs.getString("COLUMN_NAME");
                        String tipo = rs.getString("TYPE_NAME").toLowerCase().replace("character varying", "varchar");
                        int dim = rs.getInt("COLUMN_SIZE");
                        String tipoCompleto = tipo.contains("char") ? tipo + "(" + dim + ")" : tipo;
                        String chiave = pk.contains(col) ? "PK" : fk.containsKey(col) ? "FK -> " + fk.get(col) : "";
                        diz.append("| ").append(col).append(" | ").append(tipoCompleto).append(" | ")
                           .append("NO".equals(rs.getString("IS_NULLABLE")) ? "si'" : "no").append(" | ")
                           .append(chiave).append(" |\n");
                        er.append("        ").append(tipo.replace(' ', '_')).append(' ').append(col)
                          .append(pk.contains(col) ? " PK" : fk.containsKey(col) ? " FK" : "").append('\n');
                    }
                }
                er.append("    }\n");
                diz.append('\n');
            }
            er.append("```\n");
            return "# Diagramma ER e dizionario dei dati\n\n"
                    + "File generato dal test DizionarioDatiTest leggendo il database creato dalle migrazioni Flyway:\n"
                    + "coincide quindi con il DDL. Non modificarlo a mano.\n\n"
                    + "## Diagramma ER\n\n" + er + "\n## Dizionario dei dati\n\n" + diz;
        }
    }
}
