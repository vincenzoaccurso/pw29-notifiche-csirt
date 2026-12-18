package it.pw29.notifiche.ia;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RF11: toglie i dati personali dal testo prima di darlo all'assistente.
 * Ogni dato diventa un segnaposto (es. [EMAIL_1]); lo stesso dato prende sempre lo stesso segnaposto.
 * Gli indirizzi IP NON vengono tolti: sono indicatori di compromissione e servono alla classificazione.
 * Limite dichiarato: i nomi di persona non si riconoscono con regole fisse.
 */
public final class Pseudonimizzatore {

    public record Risultato(String testo, int sostituzioni) {
    }

    private record Regola(String etichetta, Pattern schema) {
    }

    // L'ordine conta: prima i dati lunghi (IBAN), poi quelli che potrebbero esserne una parte.
    private static final List<Regola> REGOLE = List.of(
            new Regola("IBAN", Pattern.compile("\\bIT\\d{2}\\s?[A-Z](?:\\s?[0-9A-Z]){22}\\b",
                    Pattern.CASE_INSENSITIVE)),
            new Regola("EMAIL", Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+")),
            new Regola("CF", Pattern.compile("\\b[A-Z]{6}\\d{2}[A-Z]\\d{2}[A-Z]\\d{3}[A-Z]\\b",
                    Pattern.CASE_INSENSITIVE)),
            new Regola("TARGA", Pattern.compile("\\b[A-Z]{2}\\s?\\d{3}\\s?[A-Z]{2}\\b")),
            new Regola("TEL", Pattern.compile("(?:\\+39[\\s.-]?)?\\b(?:3\\d{2}|0\\d{1,3})[\\s.-]?\\d{5,8}\\b")));

    private Pseudonimizzatore() {
    }

    public static Risultato pseudonimizza(String testo) {
        if (testo == null || testo.isBlank()) {
            return new Risultato("", 0);
        }
        String risultato = testo;
        int totale = 0;
        for (Regola r : REGOLE) {
            Map<String, String> segnaposti = new LinkedHashMap<>();
            Matcher m = r.schema().matcher(risultato);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                String dato = m.group();
                String segnaposto = segnaposti.computeIfAbsent(dato,
                        d -> "[" + r.etichetta() + "_" + (segnaposti.size() + 1) + "]");
                m.appendReplacement(sb, Matcher.quoteReplacement(segnaposto));
                totale++;
            }
            m.appendTail(sb);
            risultato = sb.toString();
        }
        return new Risultato(risultato, totale);
    }
}
