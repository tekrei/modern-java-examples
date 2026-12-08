package dsrmi.reader;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import dsrmi.data.Currency;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Collectors;

public class TCMBReader {

    public static void main(String[] args) {
        new TCMBReader().getCurrencies();
    }

    public List<Currency> getCurrencies() {
        System.out.println("Retrieving the currencies");
        try {
            HttpRequest request = HttpRequest.newBuilder(
                            URI.create("https://www.tcmb.gov.tr/kurlar/today.xml"))
                    .GET()
                    .build();
            byte[] xml = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofByteArray())
                    .body();

            return parseCurrencies(xml);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while retrieving TCMB currencies", e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to retrieve TCMB currencies", e);
        }
    }

    static List<Currency> parseCurrencies(byte[] xml) {
        XmlMapper mapper = XmlMapper.builder()
                .defaultUseWrapper(false)
                .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .build();

        try {
            return mapper.readValue(xml, CurrencyFeed.class).getCurrencies()
                    .stream()
                    .filter(item -> item.getCurrencyCode() != null)
                    .collect(Collectors.toList());
        } catch (tools.jackson.core.JacksonException e) {
            throw new IllegalArgumentException("Invalid TCMB currency XML: " + e.getMessage(), e);
        }
    }

    static class CurrencyFeed {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Currency")
        private List<Currency> currencies;

        public List<Currency> getCurrencies() {
            return currencies;
        }

        public void setCurrencies(List<Currency> currencies) {
            this.currencies = currencies;
        }
    }
}
