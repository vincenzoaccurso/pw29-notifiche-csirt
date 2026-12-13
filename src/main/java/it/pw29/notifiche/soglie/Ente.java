package it.pw29.notifiche.soglie;

import jakarta.persistence.*;

/** L'organizzazione soggetta a NIS2 (nel caso di studio: il Comune di Mediolano). */
@Entity
@Table(name = "ente")
public class Ente {

    public enum TipoSoggetto { ESSENZIALE, IMPORTANTE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoSoggetto tipoSoggetto;

    protected Ente() {
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoSoggetto getTipoSoggetto() { return tipoSoggetto; }
}
