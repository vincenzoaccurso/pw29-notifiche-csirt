package it.pw29.notifiche.incidente;

import it.pw29.notifiche.soglie.Fattispecie;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Una voce dello storico delle qualificazioni (IS-1 ... IS-4) di un incidente. */
@Entity
@Table(name = "qualificazione")
public class Qualificazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    private int numero;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fattispecie_codice")
    private Fattispecie fattispecie;

    private String regolaCodice;
    private LocalDateTime data;
    private String motivo;
    private boolean corrente;

    protected Qualificazione() {
    }

    public Qualificazione(Incidente incidente, int numero, Fattispecie fattispecie, String regolaCodice,
                          LocalDateTime data, String motivo) {
        this.incidente = incidente;
        this.numero = numero;
        this.fattispecie = fattispecie;
        this.regolaCodice = regolaCodice;
        this.data = data;
        this.motivo = motivo;
        this.corrente = true;
    }

    /** Una riclassificazione la sostituisce: resta nello storico ma non e' piu' quella corrente. */
    void superata() {
        this.corrente = false;
    }

    public int getNumero() { return numero; }
    public Fattispecie getFattispecie() { return fattispecie; }
    public String getRegolaCodice() { return regolaCodice; }
    public LocalDateTime getData() { return data; }
    public String getMotivo() { return motivo; }
    public boolean isCorrente() { return corrente; }
}
