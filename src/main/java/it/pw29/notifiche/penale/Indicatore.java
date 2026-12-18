package it.pw29.notifiche.penale;

import java.util.List;

/**
 * Indicatori di possibile rilevanza penale, ognuno collegato agli articoli del codice penale
 * (testo vigente dopo la L. 28 giugno 2024, n. 90). Sono una guida alla valutazione:
 * la qualificazione giuridica del fatto spetta all'autorita' giudiziaria.
 */
public enum Indicatore {

    ACCESSO_ABUSIVO("Qualcuno e' entrato senza autorizzazione in un sistema o in un account?",
            "art. 615-ter c.p. (accesso abusivo a sistema informatico)",
            "art. 615-ter, comma 3, c.p. (sistemi di interesse pubblico)"),
    COMUNICAZIONI_INTERCETTATE("Comunicazioni informatiche intercettate, impedite o interrotte da terzi?",
            "art. 617-quater c.p. (intercettazione, impedimento o interruzione illecita di comunicazioni)",
            "art. 617-quater c.p., aggravato (sistemi di interesse pubblico)"),
    DATI_DANNEGGIATI("Dati cancellati, alterati, cifrati o resi inaccessibili da terzi (es. ransomware)?",
            "art. 635-bis c.p. (danneggiamento di informazioni, dati e programmi)",
            "art. 635-ter c.p. (danneggiamento di dati pubblici o di interesse pubblico)"),
    SISTEMA_DANNEGGIATO("Un sistema danneggiato o reso inservibile da terzi (es. attacco DoS)?",
            "art. 635-quater c.p. (danneggiamento di sistemi informatici)",
            "art. 635-quinquies c.p. (danneggiamento di sistemi di pubblico interesse)"),
    FRODE("Dati o sistemi alterati per ottenere un ingiusto profitto (es. pagamenti dirottati)?",
            "art. 640-ter c.p. (frode informatica)",
            "art. 640-ter c.p. (frode informatica)"),
    MALWARE("Trovati programmi o strumenti fatti per danneggiare i sistemi (malware)?",
            "art. 635-quater.1 c.p. (detenzione e diffusione di programmi diretti a danneggiare sistemi)",
            "art. 635-quater.1 c.p., aggravato (sistemi di interesse pubblico)");

    private final String domanda;
    private final String articolo;
    private final String articoloInteressePubblico;

    Indicatore(String domanda, String articolo, String articoloInteressePubblico) {
        this.domanda = domanda;
        this.articolo = articolo;
        this.articoloInteressePubblico = articoloInteressePubblico;
    }

    public String getDomanda() { return domanda; }

    /** L'articolo da considerare, che cambia se il sistema colpito e' di interesse pubblico. */
    public String articolo(boolean interessePubblico) {
        return interessePubblico ? articoloInteressePubblico : articolo;
    }

    /** Le ipotesi di reato suggerite dagli indicatori presenti (senza ripetizioni). */
    public static List<String> ipotesi(List<Indicatore> presenti, boolean interessePubblico) {
        return presenti.stream().map(i -> i.articolo(interessePubblico)).distinct().toList();
    }
}
