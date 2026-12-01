package translator.data;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslatorProviderTest {
    @Test
    void turengEncodesQueryAndParsesProvidedHtmlWithoutNetworkAccess() {
        var requestedUrl = new AtomicReference<String>();
        var translator = new Tureng(url -> {
            requestedUrl.set(url);
            return "<div class='tureng-searchresults-col-left'>translation</div>";
        });

        var result = translator.translate(" hello world ", "english", "turkish");

        assertEquals("https://tureng.com/en/english-turkish/hello+world", requestedUrl.get());
        assertTrue(result.contains("translation"));
    }

    @Test
    void sesliSozlukEncodesUnicodeQueryAndParsesProvidedHtmlWithoutNetworkAccess() {
        var requestedUrl = new AtomicReference<String>();
        var translator = new SesliSozluk(url -> {
            requestedUrl.set(url);
            return "<div class='trans-box-shadow'>translation</div>";
        });

        var result = translator.translate("günaydın", "turkish", "english");

        assertEquals(
                "https://www.seslisozluk.net/g%C3%BCnayd%C4%B1n-nedir-ne-demek/",
                requestedUrl.get()
        );
        assertTrue(result.contains("translation"));
    }
}
