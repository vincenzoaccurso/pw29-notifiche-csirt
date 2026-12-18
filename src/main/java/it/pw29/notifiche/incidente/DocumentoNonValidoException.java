package it.pw29.notifiche.incidente;

import java.util.List;

/** Il documento non si puo' inviare: mancano campi o ci sono valori sbagliati. */
public class DocumentoNonValidoException extends RuntimeException {

    private final List<String> errori;

    public DocumentoNonValidoException(List<String> errori) {
        super("Documento incompleto o non valido");
        this.errori = errori;
    }

    public List<String> getErrori() {
        return errori;
    }
}
