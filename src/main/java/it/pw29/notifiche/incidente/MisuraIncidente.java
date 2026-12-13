package it.pw29.notifiche.incidente;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Un valore rilevato sull'evento, es. fermo_min = 31. */
@Entity
@Table(name = "misura_incidente")
public class MisuraIncidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    private String parametro;
    private BigDecimal valore;

    protected MisuraIncidente() {
    }

    public MisuraIncidente(Incidente incidente, String parametro, BigDecimal valore) {
        this.incidente = incidente;
        this.parametro = parametro;
        this.valore = valore;
    }

    public String getParametro() { return parametro; }
    public BigDecimal getValore() { return valore; }
}
