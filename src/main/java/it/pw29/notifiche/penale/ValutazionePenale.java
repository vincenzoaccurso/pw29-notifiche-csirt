package it.pw29.notifiche.penale;

import it.pw29.notifiche.incidente.Incidente;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Una valutazione della rilevanza penale. Non si modifica: una nuova valutazione si aggiunge. */
@Entity
@Table(name = "valutazione_penale")
public class ValutazionePenale {

    public enum Esito { DA_SEGNALARE, DA_APPROFONDIRE, NON_RILEVANTE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    private int numero;
    private LocalDateTime data;
    private String utente;
    private String indicatori;
    private boolean interessePubblico;
    private String ipotesi;

    @Enumerated(EnumType.STRING)
    private Esito esito;

    private String motivazione;

    protected ValutazionePenale() {
    }

    public ValutazionePenale(Incidente incidente, int numero, LocalDateTime data, String utente, String indicatori,
                             boolean interessePubblico, String ipotesi, Esito esito, String motivazione) {
        this.incidente = incidente;
        this.numero = numero;
        this.data = data;
        this.utente = utente;
        this.indicatori = indicatori;
        this.interessePubblico = interessePubblico;
        this.ipotesi = ipotesi;
        this.esito = esito;
        this.motivazione = motivazione;
    }

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public int getNumero() { return numero; }
    public LocalDateTime getData() { return data; }
    public String getUtente() { return utente; }
    public String getIndicatori() { return indicatori; }
    public boolean isInteressePubblico() { return interessePubblico; }
    public String getIpotesi() { return ipotesi; }
    public Esito getEsito() { return esito; }
    public String getMotivazione() { return motivazione; }
}
