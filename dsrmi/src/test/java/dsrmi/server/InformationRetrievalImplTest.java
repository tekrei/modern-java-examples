package dsrmi.server;

import dsrmi.data.Currency;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InformationRetrievalImplTest {
    @Test
    void convertsUsingDoublePrecisionIntermediates() {
        InformationRetrievalImpl service = new InformationRetrievalImpl(List.of(
                currency("USD", 10, 1),
                currency("EUR", 5, 1)
        ));

        assertEquals(20, service.convertCurrency("USD", "EUR", 10));
    }

    @Test
    void rejectsNonFiniteAmounts() {
        InformationRetrievalImpl service = new InformationRetrievalImpl(List.of(
                currency("USD", 1, 1),
                currency("EUR", 1, 1)
        ));

        assertThrows(IllegalArgumentException.class,
                () -> service.convertCurrency("USD", "EUR", Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> service.convertCurrency("USD", "EUR", Float.POSITIVE_INFINITY));
    }

    @Test
    void rejectsResultsOutsideFloatRange() {
        InformationRetrievalImpl overflowService = new InformationRetrievalImpl(List.of(
                currency("USD", Float.MAX_VALUE, 1),
                currency("EUR", Float.MIN_VALUE, 1)
        ));
        InformationRetrievalImpl underflowService = new InformationRetrievalImpl(List.of(
                currency("USD", Float.MIN_VALUE, 1),
                currency("EUR", Float.MAX_VALUE, 1)
        ));

        assertThrows(ArithmeticException.class,
                () -> overflowService.convertCurrency("USD", "EUR", Float.MAX_VALUE));
        assertThrows(ArithmeticException.class,
                () -> underflowService.convertCurrency("USD", "EUR", Float.MIN_VALUE));
    }

    @Test
    void rejectsNonPositiveOrNonFiniteRatesAndUnits() {
        InformationRetrievalImpl service = new InformationRetrievalImpl(List.of(
                currency("USD", 1, 0),
                currency("EUR", Float.NaN, 1)
        ));

        assertThrows(IllegalStateException.class,
                () -> service.convertCurrency("USD", "EUR", 1));
    }

    private static Currency currency(String code, float rate, float unit) {
        Currency currency = new Currency();
        currency.setCurrencyCode(code);
        currency.setUnit(unit);
        currency.setForexBuying(rate);
        currency.setForexSelling(rate);
        return currency;
    }
}
