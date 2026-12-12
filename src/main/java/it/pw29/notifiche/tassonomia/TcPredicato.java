package it.pw29.notifiche.tassonomia;

import jakarta.persistence.*;

/** Predicato: raggruppa i valori con caratteristiche affini (es. Impact, Malicious Code). */
@Entity
@Table(name = "tc_predicato")
public class TcPredicato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "macrocategoria_id")
    private TcMacrocategoria macrocategoria;

    private String codice;
    private String nome;
    private String sezione;

    protected TcPredicato() {
    }

    public Long getId() { return id; }
    public TcMacrocategoria getMacrocategoria() { return macrocategoria; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
    public String getSezione() { return sezione; }
}
