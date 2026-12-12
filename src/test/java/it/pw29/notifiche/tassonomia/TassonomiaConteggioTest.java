package it.pw29.notifiche.tassonomia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Il numero di elementi caricati deve coincidere con il documento ufficiale ACN v2.0:
 * "219 valori, ognuno appartenente a uno dei 21 predicati, organizzati in 4 macrocategorie",
 * con 19 sotto-predicati per Involved Asset.
 */
@SpringBootTest
class TassonomiaConteggioTest {

    @Autowired
    private TassonomiaService servizio;

    @Test
    void conteggioCoincideConDocumentoUfficiale() {
        ConteggioTassonomia c = servizio.conteggio("2.0");
        assertEquals(4, c.macrocategorie());
        assertEquals(21, c.predicati());
        assertEquals(19, c.sottoPredicati());
        assertEquals(219, c.valori());
    }

    @Test
    void laVersioneAttivaEla2_0() {
        assertEquals("2.0", servizio.versioneAttiva().getCodice());
    }

    @Test
    void ogniValoreDiInvolvedAssetHaUnSottoPredicato() {
        long senza = servizio.valori("2.0").stream()
                .filter(v -> v.predicato().equals("Involved Asset") && v.sottoPredicato() == null)
                .count();
        assertEquals(0, senza);
    }
}
