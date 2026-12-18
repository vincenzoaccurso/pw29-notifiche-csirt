package it.pw29.notifiche.incidente;

import java.util.Set;

/**
 * Un campo dei documenti per il CSIRT Italia: il nome nel JSON, il tipo di valore ammesso
 * e in quali documenti e' obbligatorio o facoltativo.
 *
 * @param prefissoTc per i campi della tassonomia: il predicato a cui deve appartenere il codice
 *                   (es. "BC:SE_" per la gravita'); vuoto = qualsiasi codice della tassonomia
 */
public record CampoDocumento(String nome, String etichetta, Tipo tipo, String prefissoTc,
                             Set<Documento.Tipo> obbligatorioIn, Set<Documento.Tipo> facoltativoIn,
                             String riferimento) {

    public enum Tipo { TESTO, DATA_ORA, SI_NO, FATTISPECIE, CODICE_TC, LISTA_CODICI_TC }

    public boolean obbligatorio(Documento.Tipo documento) {
        return obbligatorioIn.contains(documento);
    }

    public boolean previsto(Documento.Tipo documento) {
        return obbligatorioIn.contains(documento) || facoltativoIn.contains(documento);
    }
}
