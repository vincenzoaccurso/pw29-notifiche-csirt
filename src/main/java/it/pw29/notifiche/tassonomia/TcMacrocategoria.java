package it.pw29.notifiche.tassonomia;

import jakarta.persistence.*;

/** Macrocategoria della tassonomia: Baseline Characterization, Threat Type, Threat Actor, Additional Context. */
@Entity
@Table(name = "tc_macrocategoria")
public class TcMacrocategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "versione_id")
    private TcVersione versione;

    private String codice;
    private String nome;

    protected TcMacrocategoria() {
    }

    public Long getId() { return id; }
    public TcVersione getVersione() { return versione; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
}
