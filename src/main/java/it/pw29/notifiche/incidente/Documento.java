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

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public Tipo getTipo() { return tipo; }
    public Stato getStato() { return stato; }
    public LocalDateTime getScadenza() { return scadenza; }
    public List<VersioneDocumento> getVersioni() { return versioni; }
}
