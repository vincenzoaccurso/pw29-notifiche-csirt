package it.pw29.notifiche.incidente;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/** Impagina un documento esportato in PDF (RF8): intestazione, tabella dei campi, impronta. */
@Component
public class EsportatorePdf {

    private static final Font TITOLO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
    private static final Font NORMALE = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font GRASSETTO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font PICCOLO = FontFactory.getFont(FontFactory.COURIER, 8);

    public byte[] pdf(DocumentoService.Esportazione e) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(doc, out);
        doc.open();

        doc.add(new Paragraph(e.tipo().replace('_', ' ') + " - CSIRT Italia", TITOLO));
        doc.add(new Paragraph(e.ente() + " - incidente n. " + e.incidenteId(), NORMALE));
        doc.add(new Paragraph("Stato: " + e.stato() + " - versione " + e.versione()
                + (e.inviataIl() != null ? " - inviata il " + e.inviataIl() : " - BOZZA, non inviata")
                + " - Tassonomia ACN " + e.versioneTassonomia(), NORMALE));
        doc.add(new Paragraph(" "));

        PdfPTable tabella = new PdfPTable(new float[]{2, 3});
        tabella.setWidthPercentage(100);
        Documento.Tipo tipo = Documento.Tipo.valueOf(e.tipo());
        for (CampoDocumento campo : MatriceCampi.campiPer(tipo)) {
            tabella.addCell(cella(campo.etichetta(), GRASSETTO));
            tabella.addCell(cella(testo(e.contenuto().get(campo.nome())), NORMALE));
        }
        doc.add(tabella);

        doc.add(new Paragraph(" "));
        Paragraph impronta = new Paragraph("Impronta SHA-256 del contenuto inviato: "
                + (e.sha256() != null ? e.sha256() : "non presente (bozza)"), PICCOLO);
        impronta.setAlignment(Element.ALIGN_LEFT);
        doc.add(impronta);
        doc.close();
        return out.toByteArray();
    }

    private static PdfPCell cella(String testo, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(testo, font));
        c.setPadding(5);
        return c;
    }

    private static String testo(JsonNode v) {
        if (v == null || v.isNull()) return "-";
        if (v.isBoolean()) return v.asBoolean() ? "Si'" : "No";
        if (v.isArray()) {
            List<String> voci = new ArrayList<>();
            v.forEach(x -> voci.add(x.asString()));
            return voci.isEmpty() ? "-" : String.join(", ", voci);
        }
        String s = v.asString();
        return s.isBlank() ? "-" : s;
    }
}
