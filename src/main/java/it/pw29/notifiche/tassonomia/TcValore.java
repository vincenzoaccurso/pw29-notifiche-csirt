package it.pw29.notifiche.tassonomia;

import jakarta.persistence.*;

/** Valore: l'elemento granulare usato per classificare un evento (es. TT:MA_RA Ransomware). */
@Entity
@Table(name = "tc_valore")
public class TcValore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "versione_id")
    private TcVersione versione;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "predicato_id")
    private TcPredicato predicato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sotto_predicato_id")
    private TcSottoPredicato sottoPredicato;

    private String codice;
    private String nome;
    private String sezione;
    private String descrizione;

    protected TcValore() {
    }

    public Long getId() { return id; }
    public TcVersione getVersione() { return versione; }
    public TcPredicato getPredicato() { return predicato; }
    public TcSottoPredicato getSottoPredicato() { return sottoPredicato; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
    public String getSezione() { return sezione; }
    public String getDescrizione() { return descrizione; }
}
