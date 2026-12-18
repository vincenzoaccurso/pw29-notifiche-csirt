package it.pw29.notifiche.incidente;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Il fascicolo come viene restituito dall'API (JSON). */
public record FascicoloDto(Long id, String titolo, String descrizione, String servizio, String nomeServizio,
                           LocalDateTime dataEvidenza, LocalDateTime dataRegistrazione,
                           boolean significativo, String stato,
                           List<Misura> misure, List<QualificazioneDto> qualificazioni,
                           List<DocumentoDto> documenti) {

    public record Misura(String parametro, BigDecimal valore) {
    }

    public record QualificazioneDto(int numero, String fattispecie, String descrizione, String regola,
                                    LocalDateTime data, String motivo, boolean corrente) {
    }

    public record DocumentoDto(Long id, String tipo, String stato, LocalDateTime scadenza, int versioni,
                               LocalDateTime inviatoIl, boolean inRitardo) {
    }

    static FascicoloDto da(Incidente i, LocalDateTime adesso) {
        return new FascicoloDto(i.getId(), i.getTitolo(), i.getDescrizione(),
                i.getServizio().getCodice(), i.getServizio().getNome(),
                i.getDataEvidenza(), i.getDataRegistrazione(), i.isSignificativo(), i.getStato().name(),
                i.getMisure().stream().map(m -> new Misura(m.getParametro(), m.getValore())).toList(),
                i.getQualificazioni().stream().map(q -> new QualificazioneDto(q.getNumero(),
                        q.getFattispecie().getCodice(), q.getFattispecie().getDescrizione(), q.getRegolaCodice(),
                        q.getData(), q.getMotivo(), q.isCorrente())).toList(),
                i.getDocumenti().stream().map(d -> new DocumentoDto(d.getId(), d.getTipo().name(),
                        d.getStato().name(), d.getScadenza(), d.getVersioni().size(),
                        d.versioneInviata() == null ? null : d.versioneInviata().getInviataIl(),
                        d.inRitardo(adesso))).toList());
    }
}
