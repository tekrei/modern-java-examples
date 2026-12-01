package translator.data;

import org.jsoup.Jsoup;
import translator.utility.HttpUtility;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Function;

public class SesliSozluk implements Translator {
    private final Function<String, String> pageFetcher;

    private final Language[] supportedLanguages = new Language[]{
            new Language("Turkish", "turkish"),
            new Language("English", "english")
    };

    public SesliSozluk() {
        this(HttpUtility::executeGet);
    }

    SesliSozluk(Function<String, String> pageFetcher) {
        this.pageFetcher = Objects.requireNonNull(pageFetcher);
    }

    @Override
    public Language[] getLanguages() {
        return supportedLanguages;
    }

    @Override
    public String translate(String text, String from, String to) {
        try {
            String encodedText = URLEncoder.encode(text.trim(), StandardCharsets.UTF_8);
            String url = "https://www.seslisozluk.net/" + encodedText + "-nedir-ne-demek/";
            return Jsoup.parse(pageFetcher.apply(url)).select(".trans-box-shadow").outerHtml();
        } catch (Exception exception) {
            System.err.println("Error: " + exception.getMessage());
        }
        return "";
    }

    @Override
    public String toString() {
        return "SesliSozluk";
    }
}
