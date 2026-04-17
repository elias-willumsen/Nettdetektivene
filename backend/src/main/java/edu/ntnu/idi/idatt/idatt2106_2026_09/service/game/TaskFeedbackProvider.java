package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Provides human-readable explanations for incorrect task answers.
 *
 * <p>When a student answers incorrectly, the frontend can supply a
 * {@code feedbackKey} identifying what wrong option was chosen.
 * This component maps those keys to our Norwegian explanations that are
 * shown directly to the student, fulfilling the acceptance criterion:
 * "The student should be informed about the error and why."</p>
 *
 * <p>If no matching key is found, a generic fallback explanation is
 * returned so the student always receives useful feedback.</p>
 */
@Component
public class TaskFeedbackProvider {

    private static final String FALLBACK_EXPLANATION =
            "Svaret var ikke riktig. Les oppgaven nøye og prøv igjen!";

    /**
     * Known feedback keys and their corresponding explanations (in norwegian).
     * Keys are defined per stop point/task type to give targeted feedback.
     */
    private static final Map<String, String> EXPLANATIONS = Map.ofEntries(

            // Postkontoret (e-mail phishing tasks)
            Map.entry("CLICKED_SUSPICIOUS_LINK",
                    "Du klikket på en mistenkelig lenke. Sjekk alltid at nettadressen stemmer "
                    + "med den ekte avsenderen – svindlere bruker ofte adresser som ligner, "
                    + "for eksempel «vipps-betaling.co» i stedet for «vipps.no»."),
            Map.entry("REPLIED_WITH_PASSWORD",
                    "Du svarte med passordet ditt. Seriøse selskaper ber aldri om passordet "
                    + "ditt på e-post. Hvis du er usikker, spør alltid en voksen."),
            Map.entry("TRUSTED_FAKE_SENDER",
                    "Avsenderen så troverdig ut, men e-postadressen var falsk. "
                    + "Se nøye på hele adressen, ikke bare visningsnavnet."),

            // Nyhetskvartalet (fake news tasks)
            Map.entry("CHOSE_FAKE_ARTICLE",
                    "Du valgte den falske nyheten. Falske nyheter bruker ofte store bokstaver, "
                    + "utropstegn og overdrevne påstander for å skape frykt. "
                    + "Sjekk alltid kilden og se om andre seriøse medier skriver det samme."),
            Map.entry("MISSED_CLICKBAIT",
                    "Overskriften var click-bait. Slike overskrifter lover mer enn innholdet "
                    + "leverer, og er designet for å få deg til å klikke uten å tenke."),
            Map.entry("IGNORED_SOURCE",
                    "Du glemte å sjekke hvem som skrev artikkelen. Finn alltid ut hvem "
                    + "som er kilden – er det et kjent og troverdig nettsted?"),

            // Fotografen (AI image tasks) 
            Map.entry("MISSED_AI_IMAGE",
                    "Bildet var KI-generert, men du trodde det var ekte. Se etter tegn som "
                    + "rare detaljer på hender, urealistiske refleksjoner i øyne, "
                    + "eller rare bakgrunner."),
            Map.entry("WRONG_IMAGE_REASON",
                    "Du identifiserte riktig bilde, men valgte feil begrunnelse. "
                    + "Prøv å se nøyere på de spesifikke detaljene som skiller ekte bilder "
                    + "fra KI-genererte."),

            // Passordbanken (password tasks)
            Map.entry("CHOSE_WEAK_PASSWORD",
                    "Passordet du valgte er for svakt. Et sterkt passord er langt, "
                    + "bruker både store og små bokstaver, tall og spesialtegn, "
                    + "og er ikke basert på personlig informasjon som navn eller fødselsdato."),
            Map.entry("USED_PERSONAL_INFO",
                    "Personlig informasjon som navn, fødselsdato eller adresse gjør "
                    + "passordet lett å gjette. Bruk i stedet en tilfeldig kombinasjon "
                    + "av ord og tegn."),

            // Markedsplassen (fake shop tasks)
            Map.entry("TRUSTED_FAKE_SHOP",
                    "Nettbutikken var ikke ekte. Se etter røde flagg: veldig lave priser, "
                    + "dårlig norsk tekst, ukjent betalingsløsning og ingen synlig kontaktinfo."),
            Map.entry("IGNORED_URL",
                    "Du glemte å sjekke nettadressen. Ekte norske butikker har "
                    + "gjenkjennelige adresser med sikker tilkobling (https://)."),

            // Den sosiale møteplassen (social media tasks)
            Map.entry("SHARED_WITHOUT_CHECKING",
                    "Du delte innholdet uten å sjekke om det var sant. "
                    + "Tenk alltid én gang til før du deler, falsk informasjon spres "
                    + "raskt og kan skade andre."),
            Map.entry("INFLUENCED_BY_GROUP_PRESSURE",
                    "Mange andre delte det, men det betyr ikke at det er sant. "
                    + "Gruppepress er en vanlig måte å spre falsk informasjon på.")
    );

    /**
     * Returns an explanation for the given feedback key.
     *
     * <p>If the key is {@code null}, blank, or not recognised, a generic
     * fallback explanation is returned so the student always receives
     * actionable feedback.</p>
     *
     * @param feedbackKey key identifying the wrong answer chosen by the student
     * @return human-readable explanation of the error
     */
    public String getExplanation(String feedbackKey) {
        if (feedbackKey == null || feedbackKey.isBlank()) {
            return FALLBACK_EXPLANATION;
        }
        return EXPLANATIONS.getOrDefault(feedbackKey.toUpperCase(), FALLBACK_EXPLANATION);
    }
}
