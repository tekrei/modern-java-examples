package translator;

import org.junit.jupiter.api.Test;
import translator.data.Language;
import translator.data.TranslatorFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslatorTest {
    @Test
    void exposesSupportedTranslationProviders() {
        var providers = TranslatorFactory.getTranslators();
        assertEquals(2, providers.size());
        assertEquals("Tureng", providers.get(0).toString());
        assertEquals("SesliSozluk", providers.get(1).toString());
    }

    @Test
    void languageUsesCodesAndDescriptions() {
        var language = new Language("English", "english");
        assertEquals("english", language.getLanguage());
        assertEquals("English", language.toString());
    }
}
