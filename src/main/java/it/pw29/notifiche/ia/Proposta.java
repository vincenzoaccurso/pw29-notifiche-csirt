package it.pw29.notifiche.ia;

/**
 * Un codice proposto dall'assistente: un valore della tassonomia (es. TT:MA_RA) oppure
 * una fattispecie (IS-1...IS-4), sempre con il motivo scritto in chiaro.
 */
public record Proposta(String codice, String nome, String motivo) {
}
