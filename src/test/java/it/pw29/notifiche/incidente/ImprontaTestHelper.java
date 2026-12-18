package it.pw29.notifiche.incidente;

/** Permette ai test di altri pacchetti di calcolare un'impronta SHA-256 come fa l'applicazione. */
public final class ImprontaTestHelper {

    private ImprontaTestHelper() {
    }

    public static String sha256(String testo) {
        return DocumentoService.impronta(testo);
    }
}
