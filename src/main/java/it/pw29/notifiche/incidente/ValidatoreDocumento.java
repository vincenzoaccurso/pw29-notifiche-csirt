package it.pw29.notifiche.incidente;

import it.pw29.notifiche.soglie.FattispecieRepository;
import it.pw29.notifiche.tassonomia.TcValoreRepository;
import it.pw29.notifiche.tassonomia.TcVersioneRepository;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlla un documento prima dell'invio (RF5). Ogni adempimento ha i suoi campi obbligatori
 * (vedi MatriceCampi); i codici della tassonomia devono esistere nella versione attiva e
 * appartenere al predicato giusto (RF4).
 */
@Component
public class ValidatoreDocumento {

    private final TcVersioneRepository versioni;
    private final TcValoreRepository valori;
    private final FattispecieRepository fattispecie;

    public ValidatoreDocumento(TcVersioneRepository versioni, TcValoreRepository valori,
                               FattispecieRepository fattispecie) {
        this.versioni = versioni;
        this.valori = valori;
        this.fattispecie = fattispecie;
    }

    /** Restituisce l'elenco degli errori: vuoto se il documento si puo' inviare. */
    public List<String> errori(Documento.Tipo tipo, JsonNode contenuto) {
        List<String> errori = new ArrayList<>();
        if (contenuto == null || !contenuto.isObject()) {
            errori.add("Il documento e' vuoto");
            return errori;
        }
        String versioneTc = versioni.findByAttivaTrue().orElseThrow().getCodice();
        for (CampoDocumento campo : MatriceCampi.campiPer(tipo)) {
            JsonNode valore = contenuto.get(campo.nome());
            if (vuoto(valore)) {
                if (campo.obbligatorio(tipo)) {
                    errori.add(campo.etichetta() + " (" + campo.nome() + "): campo obbligatorio");
                }
                continue;
            }
            controllaValore(campo, valore, versioneTc, errori);
        }
        return errori;
    }

    private void controllaValore(CampoDocumento campo, JsonNode valore, String versioneTc, List<String> errori) {
        String nome = campo.nome();
        switch (campo.tipo()) {
            case TESTO -> {
                if (!valore.isString()) errori.add(nome + ": deve essere un testo");
            }
            case SI_NO -> {
                if (!valore.isBoolean()) errori.add(nome + ": deve essere true (si') o false (no)");
            }
            case DATA_ORA -> {
                try {
                    LocalDateTime.parse(valore.asString());
                } catch (DateTimeParseException e) {
                    errori.add(nome + ": data non valida, usare il formato 2026-12-10T09:00");
                }
            }
            case FATTISPECIE -> {
                if (!valore.isArray() || valore.isEmpty()) {
                    errori.add(nome + ": indicare almeno una fattispecie");
                } else {
                    for (JsonNode f : valore) {
                        if (fattispecie.findById(f.asString()).isEmpty()) {
                            errori.add(nome + ": fattispecie sconosciuta " + f.asString());
                        }
                    }
                }
            }
            case CODICE_TC -> controllaCodice(nome, valore.asString(), campo.prefissoTc(), versioneTc, errori);
            case LISTA_CODICI_TC -> {
                if (!valore.isArray() || valore.isEmpty()) {
                    errori.add(nome + ": indicare almeno un codice della tassonomia");
                } else {
                    for (JsonNode c : valore) {
                        controllaCodice(nome, c.asString(), campo.prefissoTc(), versioneTc, errori);
                    }
                }
            }
        }
    }

    private void controllaCodice(String nome, String codice, String prefisso, String versioneTc,
                                 List<String> errori) {
        if (valori.findByVersioneCodiceAndCodice(versioneTc, codice).isEmpty()) {
            errori.add(nome + ": il codice " + codice + " non esiste nella Tassonomia ACN " + versioneTc);
        } else if (!codice.startsWith(prefisso)) {
            errori.add(nome + ": il codice " + codice + " non e' del tipo richiesto (" + prefisso + "...)");
        }
    }

    private static boolean vuoto(JsonNode v) {
        return v == null || v.isNull() || (v.isString() && v.asString().isBlank()) || (v.isArray() && v.isEmpty());
    }
}
