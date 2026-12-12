package it.pw29.notifiche.tassonomia;

/** Risultato della query di conteggio, da confrontare con il documento ufficiale. */
public record ConteggioTassonomia(String versione, long macrocategorie, long predicati,
                                  long sottoPredicati, long valori) {
}
