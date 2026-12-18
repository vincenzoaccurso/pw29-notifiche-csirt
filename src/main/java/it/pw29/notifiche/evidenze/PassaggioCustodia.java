package it.pw29.notifiche.evidenze;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Un anello della catena di custodia: chi ha consegnato l'evidenza, a chi, quando e perche'. */
@Entity
@Table(name = "passaggio_custodia")
public class PassaggioCustodia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evidenza_id")
    private Evidenza evidenza;

    private int numero;
    private LocalDateTime data;
    private String daChi;
    private String aChi;
    private String motivo;
    private boolean improntaIntegra;
    private String registratoDa;

    protected PassaggioCustodia() {
    }

    PassaggioCustodia(Evidenza evidenza, int numero, LocalDateTime data, String daChi, String aChi, String motivo,
                      boolean improntaIntegra, String registratoDa) {
        this.evidenza = evidenza;
        this.numero = numero;
        this.data = data;
        this.daChi = daChi;
        this.aChi = aChi;
        this.motivo = motivo;
        this.improntaIntegra = improntaIntegra;
        this.registratoDa = registratoDa;
    }

    public int getNumero() { return numero; }
    public LocalDateTime getData() { return data; }
    public String getDaChi() { return daChi; }
    public String getAChi() { return aChi; }
    public String getMotivo() { return motivo; }
    public boolean isImprontaIntegra() { return improntaIntegra; }
    public String getRegistratoDa() { return registratoDa; }
}
