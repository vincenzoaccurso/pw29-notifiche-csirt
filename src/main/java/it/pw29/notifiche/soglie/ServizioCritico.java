package it.pw29.notifiche.soglie;

import jakarta.persistence.*;

/** Un servizio critico erogato dall'ente (S1, S2, S3). */
@Entity
@Table(name = "servizio_critico")
public class ServizioCritico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ente_id")
    private Ente ente;

    private String codice;
    private String nome;
    private String descrizione;

    protected ServizioCritico() {
    }

    public Long getId() { return id; }
    public Ente getEnte() { return ente; }
    public String getCodice() { return codice; }
    public String getNome() { return nome; }
    public String getDescrizione() { return descrizione; }
}
