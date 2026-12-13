package it.pw29.notifiche.incidente;

import java.time.LocalDateTime;

/**
 * Termini di notifica al CSIRT Italia (D.Lgs. 138/2024, art. 25; Det. ACN 379907/2025).
 * Pre-notifica e notifica si contano dall'evidenza dell'incidente; la relazione finale
 * dall'invio della notifica.
 */
public final class Scadenze {

    public static final int ORE_PRE_NOTIFICA = 24;
    public static final int ORE_NOTIFICA = 72;
    public static final int MESI_RELAZIONE_FINALE = 1;

    private Scadenze() {
    }

    public static LocalDateTime preNotifica(LocalDateTime evidenza) {
        return evidenza.plusHours(ORE_PRE_NOTIFICA);
    }

    public static LocalDateTime notifica(LocalDateTime evidenza) {
        return evidenza.plusHours(ORE_NOTIFICA);
    }

    public static LocalDateTime relazioneFinale(LocalDateTime invioNotifica) {
        return invioNotifica.plusMonths(MESI_RELAZIONE_FINALE);
    }
}
