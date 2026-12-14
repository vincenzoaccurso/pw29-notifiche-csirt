package it.pw29.notifiche.incidente;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Una versione del contenuto di un documento. Dopo l'invio non si modifica piu' (RF6). */
@Entity
@Table(name = "versione_documento")
public class VersioneDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "documento_id")
    private Documento documento;

    private int numero;

    @Lob
    private String contenutoJson;

    private LocalDateTime creataIl;
    private LocalDateTime inviataIl;
    private String hashSha256;

    protected VersioneDocumento() {
    }

    public VersioneDocumento(Documento documento, int numero, String contenutoJson, LocalDateTime creataIl) {
        this.documento = documento;
        this.numero = numero;
        this.contenutoJson = contenutoJson;
        this.creataIl = creataIl;
    }

    public int getNumero() { return numero; }
    public String getContenutoJson() { return contenutoJson; }
    public LocalDateTime getCreataIl() { return creataIl; }
    public LocalDateTime getInviataIl() { return inviataIl; }
    public String getHashSha256() { return hashSha256; }
}
