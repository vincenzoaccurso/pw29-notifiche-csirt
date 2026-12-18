package it.pw29.notifiche.ia;

import java.util.List;
import java.util.Map;

/**
 * RF11: un "motore" che legge il testo dell'incidente (gia' pseudonimizzato) e propone dei codici.
 * Il motore propone soltanto: la decisione resta sempre alla persona.
 */
public interface AssistenteClassificazione {

    /** LOCALE o CLAUDE. */
    String motore();

    /** Vero se il motore puo' essere usato adesso (es. il motore Claude solo con la chiave configurata). */
    boolean disponibile();

    /**
     * Proposte grezze: i codici vengono poi controllati sulla tassonomia attiva dal servizio.
     *
     * @param catalogo i codici ammessi (codice -> nome), utile al motore che deve sceglierli da un elenco
     */
    List<Proposta> suggerisci(String testoPseudonimizzato, Map<String, String> catalogo);
}
