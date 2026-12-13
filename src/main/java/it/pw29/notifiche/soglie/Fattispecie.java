package it.pw29.notifiche.soglie;

import jakarta.persistence.*;

/** Fattispecie di incidente significativo (IS-1 ... IS-4). */
@Entity
@Table(name = "fattispecie")
public class Fattispecie {

    @Id
    private String codice;

    private String descrizione;
    private boolean soloEssenziali;
    private String fonte;

    protected Fattispecie() {
    }

    public String getCodice() { return codice; }
    public String getDescrizione() { return descrizione; }
    public boolean isSoloEssenziali() { return soloEssenziali; }
    public String getFonte() { return fonte; }
}
