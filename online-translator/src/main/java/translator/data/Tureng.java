package translator.data;

import org.jsoup.Jsoup;
import translator.utility.HttpUtility;

import java.util.Objects;
import java.util.function.Function;

public class Tureng implements Translator {
    private final Function<String, String> pageFetcher;

    private final Language[] supportedLanguages = new Language[]{
            new Language("English", "english"),
            new Language("French", "french"),
            new Language("German", "german"),
            new Language("Turkish", "turkish")
    };

    public Tureng() {
        this(HttpUtility::executeGet);
    }

    Tureng(Function<String, String> pageFetcher) {
        this.pageFetcher = Objects.requireNonNull(pageFetcher);
    }

    public Language[] getLanguages() {
        return supportedLanguages;
    }

    public String translate(String text, String from, String to) {
        try {
            String encodedText = java.net.URLEncoder.encode(text.trim(), java.nio.charset.StandardCharsets.UTF_8);
            String url = "https://tureng.com/en/" + from + "-" + to + "/" + encodedText;
            return Jsoup.parse(pageFetcher.apply(url)).select(".tureng-searchresults-col-left").outerHtml();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        return "";
    }

    @Override
    public String toString() {
        return "Tureng";
    }
}
