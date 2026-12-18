package it.pw29.notifiche.incidente;

import it.pw29.notifiche.soglie.Ente;
import it.pw29.notifiche.soglie.ServizioCritico;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Il fascicolo dell'incidente: l'evento e tutto quello che ne deriva. */
@Entity
@Table(name = "incidente")
public class Incidente {

    public enum Stato { REGISTRATO, IN_NOTIFICA, CHIUSO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ente_id")
    private Ente ente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servizio_id")
    private ServizioCritico servizio;

    private String titolo;
    private String descrizione;
    private LocalDateTime dataEvidenza;
    private LocalDateTime dataRegistrazione;
    private boolean significativo;

    @Enumerated(EnumType.STRING)
    private Stato stato;

    @OneToMany(mappedBy = "incidente", cascade = CascadeType.ALL)
    @OrderBy("parametro")
    private List<MisuraIncidente> misure = new ArrayList<>();

    @OneToMany(mappedBy = "incidente", cascade = CascadeType.ALL)
    @OrderBy("numero")
    private List<Qualificazione> qualificazioni = new ArrayList<>();

    @OneToMany(mappedBy = "incidente", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Documento> documenti = new ArrayList<>();

    protected Incidente() {
    }

    public Incidente(Ente ente, ServizioCritico servizio, String titolo, String descrizione,
                     LocalDateTime dataEvidenza, LocalDateTime dataRegistrazione) {
        this.ente = ente;
        this.servizio = servizio;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataEvidenza = dataEvidenza;
        this.dataRegistrazione = dataRegistrazione;
        this.stato = Stato.REGISTRATO;
    }

    public void aggiungiMisura(MisuraIncidente m) { misure.add(m); }
    public void aggiungiQualificazione(Qualificazione q) { qualificazioni.add(q); }
    public void aggiungiDocumento(Documento d) { documenti.add(d); }

    /** Segna l'incidente come significativo e avvia il flusso di notifica. */
    public void avviaNotifica() {
        this.significativo = true;
        this.stato = Stato.IN_NOTIFICA;
    }

    public void chiudi() {
        this.stato = Stato.CHIUSO;
    }

    /** Il documento del tipo indicato (null se l'incidente non e' significativo). */
    public Documento documento(Documento.Tipo tipo) {
        return documenti.stream().filter(d -> d.getTipo() == tipo).findFirst().orElse(null);
    }

    /** Le fattispecie in vigore oggi (dopo eventuali riclassificazioni). */
    public List<String> fattispecieCorrenti() {
        return qualificazioni.stream().filter(Qualificazione::isCorrente)
                .map(q -> q.getFattispecie().getCodice()).toList();
    }

    public Long getId() { return id; }
    public Ente getEnte() { return ente; }
    public ServizioCritico getServizio() { return servizio; }
    public String getTitolo() { return titolo; }
    public String getDescrizione() { return descrizione; }
    public LocalDateTime getDataEvidenza() { return dataEvidenza; }
    public LocalDateTime getDataRegistrazione() { return dataRegistrazione; }
    public boolean isSignificativo() { return significativo; }
    public Stato getStato() { return stato; }
    public List<MisuraIncidente> getMisure() { return misure; }
    public List<Qualificazione> getQualificazioni() { return qualificazioni; }
    public List<Documento> getDocumenti() { return documenti; }
}
