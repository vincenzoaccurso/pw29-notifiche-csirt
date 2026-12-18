package it.pw29.notifiche.ia;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RF11, motore CLAUDE: chiede a un modello linguistico di Anthropic di scegliere i codici da un elenco chiuso.
 * E' PREDISPOSTO ma spento: si accende solo se la proprieta' app.ia.claude.api-key ha un valore
 * (variabile d'ambiente ANTHROPIC_API_KEY). Riceve solo testo gia' pseudonimizzato.
 */
@Component
@Order(2)
public class AssistenteClaude implements AssistenteClassificazione {

    static final String ISTRUZIONI = """
            Sei un assistente per la classificazione degli incidenti informatici di una pubblica amministrazione
            italiana, secondo la Tassonomia Cyber dell'ACN e le fattispecie di incidente significativo (IS-1...IS-4).
            Leggi la descrizione dell'incidente e scegli SOLO codici presenti nell'elenco fornito.
            Per ogni codice scrivi un motivo breve, in italiano, che citi il passo del testo da cui lo ricavi.
            Non inventare fatti che il testo non dice. Se il testo non basta, proponi meno codici.
            Rispondi solo con un oggetto JSON nella forma:
            {"proposte":[{"codice":"TT:MA_RA","motivo":"..."}]}
            """;

    private final String chiave;
    private final String modello;
    private final JsonMapper json;
    private AnthropicClient client;

    public AssistenteClaude(@Value("${app.ia.claude.api-key:}") String chiave,
                            @Value("${app.ia.claude.modello:claude-opus-5-5}") String modello,
                            JsonMapper json) {
        this.chiave = chiave;
        this.modello = modello;
        this.json = json;
    }

    @Override
    public String motore() {
        return "CLAUDE";
    }

    @Override
    public boolean disponibile() {
        return chiave != null && !chiave.isBlank();
    }

    @Override
    public List<Proposta> suggerisci(String testo, Map<String, String> catalogo) {
        if (!disponibile()) {
            throw new IllegalStateException("Il motore Claude non e' attivo: manca la chiave (ANTHROPIC_API_KEY)");
        }
        String elenco = catalogo.entrySet().stream()
                .map(e -> e.getKey() + " = " + e.getValue())
                .collect(Collectors.joining("\n"));
        MessageCreateParams richiesta = MessageCreateParams.builder()
                .model(modello)
                .maxTokens(4000L)
                .system(ISTRUZIONI)
                .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.LOW).build())
                // se il modello rifiuta la richiesta, il servizio ripiega da solo su un altro modello
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .addUserMessage("Codici ammessi:\n" + elenco + "\n\nDescrizione dell'incidente:\n" + testo)
                .build();
        BetaMessage risposta = client().beta().messages().create(richiesta);
        if (risposta.stopReason().filter(BetaStopReason.REFUSAL::equals).isPresent()) {
            throw new IllegalStateException("Il modello non ha risposto alla richiesta");
        }
        String testoRisposta = risposta.content().stream()
                .flatMap(b -> b.text().stream())
                .map(t -> t.text())
                .collect(Collectors.joining());
        return leggi(testoRisposta);
    }

    /** Estrae le proposte dal JSON della risposta (ignora eventuale testo prima o dopo). */
    List<Proposta> leggi(String risposta) {
        int inizio = risposta.indexOf('{');
        int fine = risposta.lastIndexOf('}');
        if (inizio < 0 || fine < inizio) {
            throw new IllegalStateException("Risposta del modello non leggibile");
        }
        JsonNode radice = json.readTree(risposta.substring(inizio, fine + 1));
        List<Proposta> proposte = new ArrayList<>();
        for (JsonNode p : radice.path("proposte")) {
            proposte.add(new Proposta(p.path("codice").asString(""), null, p.path("motivo").asString("")));
        }
        return proposte;
    }

    private synchronized AnthropicClient client() {
        if (client == null) {
            client = AnthropicOkHttpClient.builder().apiKey(chiave).build();
        }
        return client;
    }
}
