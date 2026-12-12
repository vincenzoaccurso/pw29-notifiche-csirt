package it.pw29.notifiche.tassonomia;

import jakarta.persistence.*;

/** Sotto-predicato: esiste solo per "Involved Asset" (19 gruppi, es. Hardware - Network Device). */
@Entity
@Table(name = "tc_sotto_predicato")
public class TcSottoPredicato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "predicato_id")
    private TcPredicato predicato;

    private String codice;
    private String nome;

    protected TcSottoPredicato() {
    }

    public Long getId() { return id; }
    public TcPredicato getPredicato() { return predicato; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
}
