package it.pw29.notifiche.incidente;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Uno dei tre adempimenti verso il CSIRT Italia. */
@Entity
@Table(name = "documento")
public class Documento {

    public enum Tipo { PRE_NOTIFICA, NOTIFICA, RELAZIONE_FINALE }

    public enum Stato { BOZZA, INVIATO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @Enumerated(EnumType.STRING)
    private Tipo tipo;

    @Enumerated(EnumType.STRING)
    private Stato stato;

    private LocalDateTime scadenza;

    @OneToMany(mappedBy = "documento", cascade = CascadeType.ALL)
    @OrderBy("numero")
    private List<VersioneDocumento> versioni = new ArrayList<>();

    protected Documento() {
    }

    public Documento(Incidente incidente, Tipo tipo, LocalDateTime scadenza) {
        this.incidente = incidente;
        this.tipo = tipo;
        this.stato = Stato.BOZZA;
        this.scadenza = scadenza;
    }

    /**
     * Salva un nuovo contenuto come nuova versione. Le versioni precedenti restano com'erano:
     * cosi' si vede sempre chi ha cambiato cosa e quando.
     */
    public VersioneDocumento nuovaVersione(String contenutoJson, LocalDateTime adesso) {
        if (stato != Stato.BOZZA) {
            throw new IllegalStateException("Il documento e' gia' stato inviato: non si puo' modificare");
        }
        VersioneDocumento v = new VersioneDocumento(this, versioni.size() + 1, contenutoJson, adesso);
        versioni.add(v);
        return v;
    }

    /**
     * Invio al CSIRT: l'ultima versione viene bloccata con la sua impronta e il documento
     * non accetta piu' modifiche (RF6).
     */
    public VersioneDocumento invia(LocalDateTime adesso, String impronta) {
        if (stato != Stato.BOZZA) {
            throw new IllegalStateException("Il documento e' gia' stato inviato");
        }
        VersioneDocumento ultima = ultimaVersione();
        ultima.segnaInviata(adesso, impronta);
        this.stato = Stato.INVIATO;
        return ultima;
    }

    /** La relazione finale riceve la scadenza quando viene inviata la notifica. */
    void fissaScadenza(LocalDateTime scadenza) {
        this.scadenza = scadenza;
    }

    /** La versione inviata, oppure null se il documento e' ancora in bozza. */
    public VersioneDocumento versioneInviata() {
        return versioni.stream().filter(v -> v.getInviataIl() != null).findFirst().orElse(null);
    }

    /** Vero se il documento e' stato inviato dopo la scadenza, o se e' scaduto ed e' ancora in bozza. */
    public boolean inRitardo(LocalDateTime adesso) {
        if (scadenza == null) return false;
        VersioneDocumento inviata = versioneInviata();
        return inviata != null ? inviata.getInviataIl().isAfter(scadenza) : adesso.isAfter(scadenza);
    }

    /** L'ultima versione salvata, oppure null se non ce ne sono. */
    public VersioneDocumento ultimaVersione() {
        return versioni.isEmpty() ? null : versioni.getLast();
    }

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public Tipo getTipo() { return tipo; }
    public Stato getStato() { return stato; }
    public LocalDateTime getScadenza() { return scadenza; }
    public List<VersioneDocumento> getVersioni() { return versioni; }
}
