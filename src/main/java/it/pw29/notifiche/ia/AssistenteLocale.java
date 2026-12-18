package it.pw29.notifiche.ia;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RF11, motore LOCALE: un dizionario di parole chiave (italiano e inglese) collegate ai codici
 * della tassonomia ACN e alle fattispecie. Funziona senza Internet e senza chiavi, ed e' prevedibile:
 * lo stesso testo da' sempre le stesse proposte, ognuna con la parola che l'ha fatta scattare.
 */
@Component
@Order(1)
public class AssistenteLocale implements AssistenteClassificazione {

    /** Una regola: se nel testo compare una delle parole, propone i codici con il motivo. */
    record Regola(List<String> parole, List<String> codici, String spiegazione) {
    }

    /** Le regole sono dati: per aggiungerne una basta una riga. Le parole sono gia' senza accenti. */
    static final List<Regola> REGOLE = List.of(
            new Regola(List.of("ransomware", "riscatto", "cifrat", "crittograf", "encrypt"),
                    List.of("TT:MA_RA", "TT:AV_DA", "BC:IM_AV", "BC:RO_MA", "IS-3"),
                    "dati cifrati da un programma malevolo che chiede un riscatto"),
            new Regola(List.of("spear phishing", "spear-phishing"), List.of("TT:SO_SP", "AC:VE_EM"),
                    "e-mail ingannevole mirata a persone precise"),
            new Regola(List.of("phishing", "mail truffa", "e-mail truffa", "email truffa"),
                    List.of("TT:SO_PH", "AC:VE_EM", "BC:RO_MA"),
                    "messaggio ingannevole per rubare credenziali o far aprire un file"),
            new Regola(List.of("smishing", "sms truffa"), List.of("TT:SO_SM"), "inganno tramite SMS"),
            new Regola(List.of("vishing", "telefonata truffa"), List.of("TT:SO_VI"), "inganno tramite telefonata"),
            new Regola(List.of("ddos", "denial of service", "traffico anomalo", "sovraccarico"),
                    List.of("TT:AV_DD", "BC:IM_AV", "BC:RO_MA", "IS-3"),
                    "servizio bloccato da una grande quantita' di richieste"),
            new Regola(List.of("esfiltr", "furto di dati", "fuga di dati", "data leak", "dati pubblicati",
                    "dati rubati", "dark web"),
                    List.of("BC:IM_DX", "IS-1"), "dati portati fuori dall'ente"),
            new Regola(List.of("espost", "accessibili a chiunque", "pubblicamente accessibil"),
                    List.of("BC:IM_DE", "IS-1"), "dati visibili a chi non doveva vederli"),
            new Regola(List.of("alterat", "manomess", "modificati senza", "dati modificati"),
                    List.of("BC:IM_DM", "IS-2"), "dati cambiati senza autorizzazione"),
            new Regola(List.of("accesso non autorizzato", "accesso abusivo", "intrus", "abuso dei privilegi"),
                    List.of("BC:IM_SY", "BC:RO_MA", "IS-4"),
                    "qualcuno e' entrato nei sistemi senza averne diritto"),
            new Regola(List.of("account compromess", "credenziali compromess", "credenziali rubate",
                    "password rubat"),
                    List.of("BC:IM_AC", "TT:DE_AU"), "credenziali di un utente in mano ad altri"),
            new Regola(List.of("webshell", "web shell"), List.of("TT:MA_WE", "BC:IM_AP"),
                    "programma nascosto su un server web per comandarlo da fuori"),
            new Regola(List.of("trojan", "cavallo di troia"), List.of("TT:MA_TR"),
                    "programma malevolo travestito da programma utile"),
            new Regola(List.of("virus", "malware"), List.of("TT:MA_UN", "BC:RO_MA"),
                    "programma malevolo di tipo non ancora identificato"),
            new Regola(List.of("wiper"), List.of("TT:MA_WI", "BC:IM_DM"), "programma che distrugge i dati"),
            new Regola(List.of("vulnerabilit", "exploit", "cve-"), List.of("AC:VE_EV"),
                    "ingresso sfruttando un difetto del software"),
            new Regola(List.of("vpn", "rdp", "accesso remoto", "desktop remoto"), List.of("AC:VE_EX"),
                    "ingresso attraverso un servizio di accesso da remoto"),
            new Regola(List.of("fornitore", "terza parte", "terze parti", "provider"),
                    List.of("BC:RO_TH"), "il problema nasce da un servizio esterno"),
            new Regola(List.of("errore umano", "per errore", "configurazione errata", "errata configurazione"),
                    List.of("TT:AV_MI", "BC:RO_HU"), "errore non voluto di chi gestisce il sistema"),
            new Regola(List.of("guasto", "blackout", "interruzione elettrica", "corrente elettrica",
                    "condizionamento", "raffreddamento"),
                    List.of("TT:AV_OU", "BC:RO_SY"), "fermo dovuto a un guasto, non a un attacco"),
            new Regola(List.of("alluvione", "allagament", "terremoto", "incendio", "fulmine"),
                    List.of("TT:AV_OU", "BC:RO_NA"), "fermo dovuto a un evento naturale"),
            new Regola(List.of("non disponibil", "indisponibil", "fuori servizio", "offline", "disservizio",
                    "interruzione", "non raggiungibil", "bloccat"),
                    List.of("BC:IM_AV", "IS-3"), "il servizio non funziona per gli utenti"),
            new Regola(List.of("dati personali", "dati anagrafici", "codici fiscali", "dati dei cittadini"),
                    List.of("TT:DE_PD"), "sono coinvolti dati di persone"),
            new Regola(List.of("tutti i servizi", "tutte le telecamere", "tutti gli utenti", "completamente fermo", "fermo totale", "non piu in grado",
                    "irrecuperabil"),
                    List.of("BC:SE_HI"), "l'ente non riesce piu' a erogare il servizio"),
            new Regola(List.of("parzial", "parte degli utenti", "parte dell'utenza", "alcune telecamere",
                    "rallentament"),
                    List.of("BC:SE_ME"), "il servizio funziona solo in parte"));

    @Override
    public String motore() {
        return "LOCALE";
    }

    @Override
    public boolean disponibile() {
        return true;
    }

    @Override
    public List<Proposta> suggerisci(String testo, Map<String, String> catalogo) {
        String t = normalizza(testo);
        Map<String, Proposta> proposte = new LinkedHashMap<>();
        for (Regola r : REGOLE) {
            String trovata = r.parole().stream().filter(t::contains).findFirst().orElse(null);
            if (trovata == null) {
                continue;
            }
            for (String codice : r.codici()) {
                proposte.putIfAbsent(codice, new Proposta(codice, null,
                        "Nel testo compare \"" + trovata + "\": " + r.spiegazione()));
            }
        }
        return new ArrayList<>(proposte.values());
    }

    /** Minuscole e senza accenti, cosi' "disponibilità" e "disponibilita" sono uguali. */
    static String normalizza(String testo) {
        if (testo == null) {
            return "";
        }
        String senzaAccenti = Normalizer.normalize(testo, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return senzaAccenti.toLowerCase(Locale.ROOT).replace('’', '\'');
    }
}
