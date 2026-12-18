package it.pw29.notifiche.evidenze;

import it.pw29.notifiche.audit.AuditService;
import it.pw29.notifiche.incidente.Incidente;
import it.pw29.notifiche.incidente.IncidenteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * RF10: acquisizione delle evidenze con impronta SHA-256 e catena di custodia.
 * Ad ogni passaggio l'impronta viene ricalcolata sul file conservato: se non coincide,
 * il passaggio viene comunque registrato ma segnalato come NON integro.
 */
@Service
@Transactional
public class EvidenzaService {

    private final EvidenzaRepository evidenze;
    private final IncidenteRepository incidenti;
    private final AuditService audit;
    private final Clock orologio;
    private final Path cartella;

    public EvidenzaService(EvidenzaRepository evidenze, IncidenteRepository incidenti, AuditService audit,
                           Clock orologio, @Value("${app.evidenze.cartella}") String cartella) {
        this.evidenze = evidenze;
        this.incidenti = incidenti;
        this.audit = audit;
        this.orologio = orologio;
        this.cartella = Path.of(cartella);
    }

    public Evidenza acquisisci(Long incidenteId, String descrizione, String fonte, String nomeFile,
                               String tipoMime, InputStream contenuto) {
        Incidente inc = incidenti.findById(incidenteId)
                .orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + incidenteId));
        if (descrizione == null || descrizione.isBlank() || fonte == null || fonte.isBlank()) {
            throw new IllegalArgumentException("Descrizione e fonte dell'evidenza sono obbligatorie");
        }
        try {
            Files.createDirectories(cartella);
            // Il file si salva con un nome casuale: il nome originale resta nel database
            Path destinazione = cartella.resolve(UUID.randomUUID() + ".bin");
            String impronta;
            try (DigestInputStream in = new DigestInputStream(contenuto, MessageDigest.getInstance("SHA-256"))) {
                Files.copy(in, destinazione);
                impronta = HexFormat.of().formatHex(in.getMessageDigest().digest());
            }
            destinazione.toFile().setReadOnly();
            int numero = evidenze.findByIncidenteIdOrderByNumero(incidenteId).size() + 1;
            String utente = AuditService.utenteCollegato();
            Evidenza e = evidenze.save(new Evidenza(inc, numero, descrizione, fonte, nomeFile, tipoMime,
                    Files.size(destinazione), impronta, LocalDateTime.now(orologio), utente,
                    destinazione.toString()));
            audit.registra("EVIDENZA_ACQUISITA", incidenteId, null,
                    "E-" + numero + " " + nomeFile + ", SHA-256 " + impronta);
            return e;
        } catch (IOException ex) {
            throw new UncheckedIOException("Impossibile salvare l'evidenza", ex);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Registra la consegna dell'evidenza a un'altra persona o ufficio, verificandone prima l'integrita'. */
    public PassaggioCustodia passaggio(Long evidenzaId, String aChi, String motivo) {
        if (aChi == null || aChi.isBlank() || motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Indicare a chi viene consegnata l'evidenza e il motivo");
        }
        Evidenza e = trova(evidenzaId);
        boolean integra = integra(e);
        PassaggioCustodia p = e.aggiungiPassaggio(LocalDateTime.now(orologio), e.custodeAttuale(), aChi, motivo,
                integra, AuditService.utenteCollegato());
        audit.registra("PASSAGGIO_CUSTODIA", e.getIncidente().getId(), null, "E-" + e.getNumero() + " da "
                + p.getDaChi() + " a " + aChi + (integra ? ", impronta integra" : ", ATTENZIONE: impronta NON integra"));
        return p;
    }

    @Transactional(readOnly = true)
    public boolean verifica(Long evidenzaId) {
        return integra(trova(evidenzaId));
    }

    @Transactional(readOnly = true)
    public List<Evidenza> perIncidente(Long incidenteId) {
        List<Evidenza> lista = evidenze.findByIncidenteIdOrderByNumero(incidenteId);
        lista.forEach(e -> e.getPassaggi().size()); // carica i passaggi dentro la transazione
        return lista;
    }

    @Transactional(readOnly = true)
    public Evidenza trova(Long id) {
        Evidenza e = evidenze.findById(id).orElseThrow(() -> new NoSuchElementException("Evidenza non trovata: " + id));
        e.getPassaggi().size();
        return e;
    }

    private boolean integra(Evidenza e) {
        try (InputStream in = Files.newInputStream(Path.of(e.getPercorso()))) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) md.update(buf, 0, n);
            return HexFormat.of().formatHex(md.digest()).equals(e.getSha256());
        } catch (IOException ex) {
            return false; // file mancante o illeggibile: non integro
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
