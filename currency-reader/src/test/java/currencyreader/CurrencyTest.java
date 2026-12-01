package currencyreader;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrencyTest {
    @Test
    void storesAndFormatsCurrencyValues() {
        Currency currency = new Currency();
        currency.setCurrencyCode("USD");
        currency.setCurrencyName("US Dollar");
        currency.setUnit(1);
        currency.setForexBuying(35.5f);

        assertEquals("USD", currency.toString());
        assertEquals("US Dollar", currency.getCurrencyName());
        assertEquals(35.5f, currency.getForexBuying());
    }
}
