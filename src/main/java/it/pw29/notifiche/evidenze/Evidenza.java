package it.pw29.notifiche.evidenze;

import it.pw29.notifiche.incidente.Incidente;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Un'evidenza digitale del fascicolo (un log, una copia di un file, una schermata...). */
@Entity
@Table(name = "evidenza")
public class Evidenza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    private int numero;
    private String descrizione;
    private String fonte;
    private String nomeFile;
    private String tipoMime;
    private long dimensione;

    @Column(updatable = false)
    private String sha256;

    private LocalDateTime acquisitaIl;
    private String acquisitaDa;
    private String percorso;

    @OneToMany(mappedBy = "evidenza", cascade = CascadeType.ALL)
    @OrderBy("numero")
    private List<PassaggioCustodia> passaggi = new ArrayList<>();

    protected Evidenza() {
    }

    public Evidenza(Incidente incidente, int numero, String descrizione, String fonte, String nomeFile,
                    String tipoMime, long dimensione, String sha256, LocalDateTime acquisitaIl,
                    String acquisitaDa, String percorso) {
        this.incidente = incidente;
        this.numero = numero;
        this.descrizione = descrizione;
        this.fonte = fonte;
        this.nomeFile = nomeFile;
        this.tipoMime = tipoMime;
        this.dimensione = dimensione;
        this.sha256 = sha256;
        this.acquisitaIl = acquisitaIl;
        this.acquisitaDa = acquisitaDa;
        this.percorso = percorso;
    }

    public PassaggioCustodia aggiungiPassaggio(LocalDateTime data, String daChi, String aChi, String motivo,
                                               boolean integra, String registratoDa) {
        PassaggioCustodia p = new PassaggioCustodia(this, passaggi.size() + 1, data, daChi, aChi, motivo,
                integra, registratoDa);
        passaggi.add(p);
        return p;
    }

    /** Chi ha l'evidenza adesso: il destinatario dell'ultimo passaggio. */
    public String custodeAttuale() {
        return passaggi.isEmpty() ? acquisitaDa : passaggi.getLast().getAChi();
    }

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public int getNumero() { return numero; }
    public String getDescrizione() { return descrizione; }
    public String getFonte() { return fonte; }
    public String getNomeFile() { return nomeFile; }
    public String getTipoMime() { return tipoMime; }
    public long getDimensione() { return dimensione; }
    public String getSha256() { return sha256; }
    public LocalDateTime getAcquisitaIl() { return acquisitaIl; }
    public String getAcquisitaDa() { return acquisitaDa; }
    public String getPercorso() { return percorso; }
    public List<PassaggioCustodia> getPassaggi() { return passaggi; }
}
