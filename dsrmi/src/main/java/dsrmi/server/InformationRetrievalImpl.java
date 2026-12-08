package dsrmi.server;

import dsrmi.data.Currency;
import dsrmi.interfaces.InformationRetrieval;
import dsrmi.reader.TCMBReader;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class InformationRetrievalImpl implements
        InformationRetrieval {

    final List<Currency> currencies;

    public InformationRetrievalImpl() {
        this(new TCMBReader().getCurrencies());
    }

    InformationRetrievalImpl(List<Currency> currencies) {
        this.currencies = List.copyOf(currencies);
    }

    public static void main(String[] args) {
        try {
            InformationRetrievalImpl service = new InformationRetrievalImpl();
            System.out.printf("Retrieved %d currencies%n", service.currencies.size());
            InformationRetrieval stub = (InformationRetrieval) UnicastRemoteObject.exportObject(service, 0);

            Registry registry = LocateRegistry.createRegistry(1099);
            registry.bind("InformationRetrieval", stub);
            System.out.println("Information retrieval is ready");
        } catch (Exception e) {
            System.err.println("Information retrieval exception: " + e);
            System.err.println("Error: " + e.getMessage());
        }
    }

    public String[] getCurrencies() {
        System.out.printf("Sending %d currencies%n", currencies.size());
        return currencies.stream().map(Currency::getCurrencyCode).toArray(String[]::new);
    }

    public float convertCurrency(String kod1, String kod2, float amount) {
        if (!Float.isFinite(amount)) {
            throw new IllegalArgumentException("Amount must be finite");
        }
        Currency kod1Currency = getCurrency(kod1);
        Currency kod2Currency = getCurrency(kod2);
        if (kod1Currency != null && kod2Currency != null) {
            float sourceBuying = kod1Currency.getForexBuying();
            float sourceUnit = kod1Currency.getUnit();
            float targetSelling = kod2Currency.getForexSelling();
            float targetUnit = kod2Currency.getUnit();
            if (!isPositiveFinite(sourceBuying) || !isPositiveFinite(sourceUnit)
                    || !isPositiveFinite(targetSelling) || !isPositiveFinite(targetUnit)) {
                throw new IllegalStateException("Currency rates and units must be finite and positive");
            }

            double sourceRate = (double) sourceBuying / sourceUnit;
            double targetRate = (double) targetSelling / targetUnit;
            double convertedAmount = sourceRate * amount / targetRate;
            if (!Double.isFinite(convertedAmount) || Math.abs(convertedAmount) > Float.MAX_VALUE) {
                throw new ArithmeticException("Converted amount exceeds the supported range");
            }
            float result = (float) convertedAmount;
            if (convertedAmount != 0 && result == 0) {
                throw new ArithmeticException("Converted amount is below the supported range");
            }

            System.out.printf("%s %s is equal to %s %s%n", amount, kod1, result, kod2);
            return result;
        }
        return 0f;
    }

    private Currency getCurrency(String currencyCode) {
        for (Currency currency : currencies) {
            if (currency.getCurrencyCode().equals(currencyCode)) {
                System.out.printf("Sending currency%s%n", currency);
                return currency;
            }
        }
        return null;
    }

    private static boolean isPositiveFinite(float value) {
        return Float.isFinite(value) && value > 0;
    }
}
