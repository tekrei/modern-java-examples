/*
 * BirOperation Java ile yazilmis ve Genetik Algoritma kullanimini ornekleme
 * amaci guden bir ozgur yazilimdir.
 * Copyright (C) 2007
 *
 * BirOperation is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 */
package oneoperation.utility;

import oneoperation.exception.EarlyConvergenceException;
import oneoperation.exception.FractionDivideException;

import java.util.Random;

/**
 * Bu sinif number calculation ve metine donusturme operationlerini kolaylastirmak ve
 * saklanmasi gereken verileri saklamak icin kullanilmaktadir
 */
public class NumberUtility {

    // Operators
    public static final int KULLANMA = 0;
    public static final int ARTI = 1;
    public static final int EKSI = 2;
    public static final int CARPI = 3;
    public static final int BOLU = 4;
    // Bu sinif bir singleton desen gerceklestirimidir
    private static NumberUtility instance = null;
    // Random number uretecimiz
    private final Random generator;
    // Ulasmaya runningtigimiz number
    private int targetNumber;
    // Calculationda kullanilacak numbers
    private int[] calculationNumbersi;

    private NumberUtility() {
        // Firstlendigi zaman random number uretecini firstleyelim
        generator = new Random();
    }

    /**
     * Singleton ornek dondurucu
     */
    public static NumberUtility getInstance() {
        if (instance == null) {
            instance = new NumberUtility();
        }
        return instance;
    }

    /**
     * Calculationda kullanilacak olan numbersi ve target numberyi saklamak icin
     * kullanilan metot. Bu metot genetik algoritma runningtirilmadan once
     * cagrilmalidir
     *
     * @param _calculationNumbersi calculationda kullanilacak olan numbers
     * @param _targetNumber         ulasmaya runningtigimiz target number
     */
    public void initialize(int[] _calculationNumbersi, int _targetNumber) {
        targetNumber = _targetNumber;
        calculationNumbersi = _calculationNumbersi;
    }

    public int getTargetNumber() {
        return targetNumber;
    }

    /**
     * Bu metodun amaci random number uretmek Bu numbers calculation numbersi
     * dizisine indisleri icermektedir Ayrica uretilen numbersin tekrar etmemesi
     * saglaniyor
     *
     * @return random uretilmis 6 elemanli int dizisi
     */
    public int[] getRandomNumbers() {
        int[] result = {-1, -1, -1, -1, -1, -1};
        int uretilen = nextInt(6);

        for (int i = 0; i < 6; i++) {
            while (contains(result, uretilen)) {
                uretilen = nextInt(6);
            }
            result[i] = uretilen;
        }
        return result;
    }

    /**
     * ikinci parametrede verilen degerin birinci parametredeki dizide olup
     * olmadigini kontrol eden metot
     *
     * @param array  kontrol edilecek dizi
     * @param _deger dizide aranacak olan deger
     * @return deger dizide varsa true, yoksa false
     */
    private boolean contains(int[] array, int _deger) {
        for (int anArray : array) {
            if (anArray == _deger) {
                return true;
            }
        }
        return false;
    }

    /**
     * Bu metodun amaci random operator uretmek
     *
     * @return random uretilmis 5 elemanli int dizisi
     */
    public int[] getRandomOperators() {
        int[] result = new int[5];

        for (int i = 0; i < 5; i++) {
            result[i] = nextInt(5);
        }
        return result;
    }

    /**
     * Random uretilen noktali number ureten metot
     *
     * @return random uretilmis noktali number
     */
    public float nextFloat() {
        return generator.nextFloat();
    }

    /**
     * 0 ile (ustSinir-1) arasinda random tamnumber ureten metot
     *
     * @param ustSinir araligin ust siniri
     * @return uretilen random number
     */
    public int nextInt(int ustSinir) {

        return generator.nextInt(ustSinir);
    }

    /**
     * Bu metot girilen parametrelere gore calculation resultunu uretiyor
     *
     * @param numbers     calculationda kullanilacak numbersa indisler
     * @param operators calculationda kullanilacak operators
     * @return calculation resultu (tamnumber)
     * @throws FractionDivideException   eger bolme operationi tamnumber result uretmiyorsa
     * @throws EarlyConvergenceException calculationnin erken asamalarinda targete ulasirsak
     */
    public int getCalculationResult(int[] numbers, int[] operators)
            throws FractionDivideException, EarlyConvergenceException {
        int calculationResult;
        int whichNumber;
        int start = 0;
        calculationResult = calculationNumbersi[numbers[0]];
        whichNumber = 1;
        for (int i = start; i < operators.length; i++) {
            if (operators[i] == NumberUtility.KULLANMA) {
                whichNumber++;
                continue;
            }
            int number = calculationNumbersi[numbers[whichNumber]];
            whichNumber++;
            if (operators[i] == NumberUtility.ARTI) {
                calculationResult += number;
            }
            if (operators[i] == NumberUtility.CARPI) {
                calculationResult *= number;
            }
            if (operators[i] == NumberUtility.BOLU) {
                if (calculationResult % number != 0) {
                    // FIX Bolme operationinde mutlaka tam number elde etmeliyiz
                    // FIX her seferinde yeni bir ornek yaratmak
                    // gereksiz zaman harcatiyordu bunun yerine
                    // singleton kullanildi
                    throw FractionDivideException.getInstance();
                }
                calculationResult /= number;
            }
            if (operators[i] == NumberUtility.EKSI) {
                calculationResult -= number;
            }
            if (calculationResult == targetNumber) {
                throw new EarlyConvergenceException((i + 1));
            }
        }
        return calculationResult;
    }

    /**
     * Calculationyi ekrana basmayi kolaylastiran metot
     *
     * @param numbers     calculationda kullanilacak numbersa indisler
     * @param operators calculationda kullanilacak operators
     * @return calculation metini
     */
    public String toString(int[] numbers, int[] operators) {
        int whichNumber;
        int start = 0;
        StringBuilder text = new StringBuilder();
        text.append(calculationNumbersi[numbers[0]]);
        whichNumber = 1;
        for (int i = start; i < operators.length; i++) {
            if (operators[i] == NumberUtility.KULLANMA) {
                whichNumber++;
                continue;
            }
            int number = calculationNumbersi[numbers[whichNumber]];
            if (operators[i] == NumberUtility.ARTI) {
                text.append("+").append(number);
            }
            if (operators[i] == NumberUtility.CARPI) {
                text.append("*").append(number);
            }
            if (operators[i] == NumberUtility.BOLU) {
                text.append("/").append(number);
            }
            if (operators[i] == NumberUtility.EKSI) {
                text.append("-").append(number);
            }
            whichNumber++;
        }
        return text.toString();
    }
}
