package dsrmi;

import dsrmi.data.Currency;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrencyTest {
    @Test
    void serializesCurrencyValuesThroughBeanMethods() {
        Currency currency = new Currency();
        currency.setCurrencyCode("EUR");
        currency.setCurrencyName("Euro");
        currency.setUnit(1);
        currency.setForexBuying(38.2f);

        assertEquals("EUR", currency.getCurrencyCode());
        assertEquals("Euro", currency.getCurrencyName());
        assertEquals(38.2f, currency.getForexBuying());
    }
}
