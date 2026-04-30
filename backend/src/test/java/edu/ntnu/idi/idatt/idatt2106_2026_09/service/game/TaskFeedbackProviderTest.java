package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TaskFeedbackProvider}.
 */
class TaskFeedbackProviderTest {

    private TaskFeedbackProvider provider;

    @BeforeEach
    void setUp() {
        provider = new TaskFeedbackProvider();
    }

    /**
     * Ensures that the feedback provider returns a non-empty explanation for a known key.
     */
    @Test
    void getExplanation_withKnownKey_shouldReturnSpecificExplanation() {
        String explanation = provider.getExplanation("CLICKED_SUSPICIOUS_LINK");
        assertNotNull(explanation);
        assertFalse(explanation.isBlank());
    }

    /**
     * Ensures that the feedback provider returns a fallback explanation for an unknown key.
     */
    @Test
    void getExplanation_withNullKey_shouldReturnFallback() {
        String explanation = provider.getExplanation(null);
        assertNotNull(explanation);
        assertFalse(explanation.isBlank());
    }

    /**
     * Ensures that the feedback provider returns a fallback explanation for an empty key.
     */
    @Test
    void getExplanation_withBlankKey_shouldReturnFallback() {
        String explanation = provider.getExplanation("   ");
        assertNotNull(explanation);
        assertFalse(explanation.isBlank());
    }

    /**
     * Ensures that the feedback provider returns a fallback explanation for an unknown key.
     */
    @Test
    void getExplanation_withUnknownKey_shouldReturnFallback() {
        String explanation = provider.getExplanation("TOTALLY_UNKNOWN_KEY");
        assertNotNull(explanation);
        assertFalse(explanation.isBlank());
    }

    /**
     * Ensures that the feedback provider is case-insensitive.
     */
    @Test
    void getExplanation_isCaseInsensitive() {
        String lower = provider.getExplanation("clicked_suspicious_link");
        String upper = provider.getExplanation("CLICKED_SUSPICIOUS_LINK");
        assertEquals(upper, lower);
    }

    /**
     * Ensures that the feedback provider mentions the source of the feedback.
     */
    @Test
    void getExplanation_forChooseFakeArticle_shouldMentionSource() {
        String explanation = provider.getExplanation("CHOSE_FAKE_ARTICLE");
        assertTrue(explanation.contains("kilde") || explanation.contains("kilden"),
                "Explanation should mention checking the source");
    }

    /**
     * Ensures that the feedback provider mentions the strength of the password.
     */
    @Test
    void getExplanation_forWeakPassword_shouldMentionStrength() {
        String explanation = provider.getExplanation("CHOSE_WEAK_PASSWORD");
        assertTrue(explanation.contains("passord"),
                "Explanation should mention password strength");
    }
}
