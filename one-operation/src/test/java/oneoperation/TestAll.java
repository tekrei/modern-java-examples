package oneoperation;

import oneoperation.exception.FractionDivideException;
import oneoperation.exception.EarlyConvergenceException;
import oneoperation.utility.NumberUtility;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class TestAll {

    @Test
    void testCompareTo() {
        NumberUtility.getInstance().initialize(new int[]{5, 10, 5, 5, 10, 10},
                100);
        int[] siralama = new int[]{0, 1, 2, 3, 4, 5};
        // Calculation resultu : 80 Fitness : 20
        Chromosome chromosome1 = new Chromosome(siralama,
                new int[]{NumberUtility.ARTI, NumberUtility.CARPI, NumberUtility.EKSI,
                        NumberUtility.KULLANMA, NumberUtility.ARTI});
        assertEquals(20, chromosome1.fitness());
        // Calculation resultu : 3850 Fitness : 3750
        Chromosome chromosome2 = new Chromosome(siralama, new int[]{NumberUtility.ARTI,
                NumberUtility.CARPI, NumberUtility.CARPI, NumberUtility.ARTI, NumberUtility.CARPI});
        assertEquals(3750, chromosome2.fitness());
        // Calculation resultu : 100 fitness : 0
        Chromosome chromosome3 = new Chromosome(siralama, new int[]{
                NumberUtility.KULLANMA, NumberUtility.ARTI, NumberUtility.KULLANMA,
                NumberUtility.CARPI, NumberUtility.KULLANMA});
        assertEquals(0, chromosome3.fitness());
        // kromozom3>kromozom1>kromozom2
        assertTrue(chromosome3.compareTo(chromosome1) < 0);
        assertTrue(chromosome3.compareTo(chromosome2) < 0);
        assertTrue(chromosome1.compareTo(chromosome2) < 0);
    }

    @Test
    void testGetCalculationResultu() throws Exception {
        NumberUtility.getInstance().initialize(new int[]{5, 7, 9, 9, 25, 10}, 8);
        int[] siralama = {0, 1, 2, 3, 4, 5};
        // operation : (((5+7)*9)-25)/10 = (Tam number result dondurmeli)
        try {
            NumberUtility.getInstance().getCalculationResult(
                    siralama,
                    new int[]{NumberUtility.ARTI, NumberUtility.CARPI,
                            NumberUtility.KULLANMA, NumberUtility.EKSI, NumberUtility.BOLU});
            fail("");
        } catch (FractionDivideException e) {
            assertTrue(true);
        }
        // operation : (((5*9)+9)-25)*10 = 290 (Tam number result dondurmeli)
        assertEquals(290, NumberUtility.getInstance().getCalculationResult(
                siralama,
                new int[]{NumberUtility.KULLANMA, NumberUtility.CARPI, NumberUtility.ARTI,
                        NumberUtility.EKSI, NumberUtility.CARPI}));
        // operation : (((5+7)*9)*9-25) = 947 (Tam number result dondurmeli)
        assertEquals(947, NumberUtility.getInstance().getCalculationResult(
                siralama,
                new int[]{NumberUtility.ARTI, NumberUtility.CARPI, NumberUtility.CARPI,
                        NumberUtility.EKSI, NumberUtility.KULLANMA}));
        // operation : 25+2*7*5*1=472
        NumberUtility.getInstance().initialize(new int[]{25, 2, 7, 5, 1, 2}, 472);
        assertEquals(945, NumberUtility.getInstance().getCalculationResult(
                siralama,
                new int[]{NumberUtility.ARTI, NumberUtility.CARPI, NumberUtility.CARPI,
                        NumberUtility.CARPI, NumberUtility.KULLANMA}));
    }

    @Test
    void testGetRandomNumbers() {
        // Uretilen numbersin bizim verdigimiz numbersi disinda number icermemesi
        // gerekiyor ve hepsini icermesi gerekiyor
        NumberUtility.getInstance().initialize(new int[]{0, 1, 2, 3, 4, 5}, 0);

        int[] random = NumberUtility.getInstance().getRandomNumbers();
        assertEquals(6, random.length);
        assertTrue(Arrays.stream(random).allMatch(value -> value >= 0 && value <= 5));
        assertEquals(6, Arrays.stream(random).distinct().count());
    }

    @Test
    void testUnusedOperatorsDoNotConsumeNumbers() throws Exception {
        NumberUtility.getInstance().initialize(new int[]{5, 7, 9, 9, 25, 10}, 108);
        int[] siralama = {0, 1, 2, 3, 4, 5};
        int[] operators = {
                NumberUtility.ARTI,
                NumberUtility.KULLANMA,
                NumberUtility.CARPI,
                NumberUtility.KULLANMA,
                NumberUtility.KULLANMA
        };

        assertThrows(EarlyConvergenceException.class,
                () -> NumberUtility.getInstance().getCalculationResult(siralama, operators));
    }
}
