package it.pw29.notifiche.evidenze;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/** API del registro delle evidenze (RF10). */
@RestController
public class EvidenzaController {

    private final EvidenzaService servizio;

    public EvidenzaController(EvidenzaService servizio) {
        this.servizio = servizio;
    }

    public record EvidenzaDto(Long id, String codice, String descrizione, String fonte, String nomeFile,
                              long dimensione, String sha256, LocalDateTime acquisitaIl, String acquisitaDa,
                              String custodeAttuale, List<Passaggio> passaggi) {

        public record Passaggio(int numero, LocalDateTime data, String daChi, String aChi, String motivo,
                                boolean improntaIntegra, String registratoDa) {
        }

        static EvidenzaDto da(Evidenza e) {
            return new EvidenzaDto(e.getId(), "E-" + e.getNumero(), e.getDescrizione(), e.getFonte(),
                    e.getNomeFile(), e.getDimensione(), e.getSha256(), e.getAcquisitaIl(), e.getAcquisitaDa(),
                    e.custodeAttuale(), e.getPassaggi().stream().map(p -> new Passaggio(p.getNumero(), p.getData(),
                    p.getDaChi(), p.getAChi(), p.getMotivo(), p.isImprontaIntegra(), p.getRegistratoDa())).toList());
        }
    }

    public record NuovoPassaggio(@NotBlank(message = "Indicare a chi viene consegnata") String aChi,
                                 @NotBlank(message = "Indicare il motivo") String motivo) {
    }

    public record Verifica(boolean integra) {
    }

    @GetMapping("/api/incidenti/{id}/evidenze")
    public List<EvidenzaDto> elenco(@PathVariable Long id) {
        return servizio.perIncidente(id).stream().map(EvidenzaDto::da).toList();
    }

    @PostMapping(value = "/api/incidenti/{id}/evidenze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EvidenzaDto acquisisci(@PathVariable Long id, @RequestParam("file") MultipartFile file,
                                  @RequestParam String descrizione, @RequestParam String fonte) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Il file e' vuoto");
        }
        Evidenza e = servizio.acquisisci(id, descrizione, fonte, file.getOriginalFilename(),
                file.getContentType(), file.getInputStream());
        return EvidenzaDto.da(servizio.trova(e.getId()));
    }

    @PostMapping("/api/evidenze/{id}/passaggi")
    public EvidenzaDto passaggio(@PathVariable Long id, @Valid @RequestBody NuovoPassaggio p) {
        servizio.passaggio(id, p.aChi(), p.motivo());
        return EvidenzaDto.da(servizio.trova(id));
    }

    @GetMapping("/api/evidenze/{id}/verifica")
    public Verifica verifica(@PathVariable Long id) {
        return new Verifica(servizio.verifica(id));
    }

    @GetMapping("/api/evidenze/{id}/file")
    public ResponseEntity<FileSystemResource> scarica(@PathVariable Long id) {
        Evidenza e = servizio.trova(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + e.getNomeFile().replace("\"", "") + "\"")
                .body(new FileSystemResource(Path.of(e.getPercorso())));
    }
}
