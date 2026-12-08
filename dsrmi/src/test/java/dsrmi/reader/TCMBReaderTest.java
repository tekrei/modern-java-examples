package dsrmi.reader;

import dsrmi.data.Currency;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TCMBReaderTest {
    @Test
    void parsesCurrencyElementsAndTheirAttributesFromFeed() {
        String xml = """
                <Tarih_Date Tarih="07.12.2026" Date="12/07/2026" Bulten_No="2026/230">
                    <Currency CrossOrder="0" Kod="USD" CurrencyCode="USD">
                        <Unit>1</Unit>
                        <Isim>ABD DOLARI</Isim>
                        <CurrencyName>US DOLLAR</CurrencyName>
                        <ForexBuying>50.9287</ForexBuying>
                        <ForexSelling>51.0205</ForexSelling>
                    </Currency>
                    <Currency CrossOrder="1" Kod="EUR" CurrencyCode="EUR">
                        <Unit>1</Unit>
                        <Isim>EURO</Isim>
                        <CurrencyName>EURO</CurrencyName>
                        <ForexBuying>59.1234</ForexBuying>
                        <ForexSelling>59.2345</ForexSelling>
                    </Currency>
                    <Currency CrossOrder="0" Kod="XDR" CurrencyCode="XDR">
                        <Unit>1</Unit>
                        <Isim>SPECIAL DRAWING RIGHT</Isim>
                        <CurrencyName>SPECIAL DRAWING RIGHT (SDR)</CurrencyName>
                        <ForexBuying>68.1782</ForexBuying>
                        <ForexSelling/>
                        <BanknoteBuying/>
                        <BanknoteSelling/>
                        <CrossRateUSD/>
                        <CrossRateOther>1.33749</CrossRateOther>
                    </Currency>
                </Tarih_Date>
                """;

        List<Currency> currencies =
                TCMBReader.parseCurrencies(xml.getBytes(StandardCharsets.UTF_8));

        assertEquals(3, currencies.size());
        assertEquals("USD", currencies.get(0).getCurrencyCode());
        assertEquals("US DOLLAR", currencies.get(0).getCurrencyName());
        assertEquals(50.9287f, currencies.get(0).getForexBuying());
        assertEquals("EUR", currencies.get(1).getCurrencyCode());
        assertEquals("XDR", currencies.get(2).getCurrencyCode());
        assertEquals(0f, currencies.get(2).getForexSelling());
    }
}
