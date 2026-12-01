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
package oneoperation;

import oneoperation.exception.EarlyConvergenceException;
import oneoperation.exception.FractionDivideException;
import oneoperation.utility.NumberUtility;

import java.util.Arrays;

/**
 * Bu sinif individuallerimizin (krozomlarin) genlerini saklayan ve ilgili
 * metotlarini gerceklestiren siniftir.
 */
public class Chromosome implements Comparable<Chromosome> {

    // Calculation numbersinin kullanim sirasini tutan saha
    private int[] numbers;
    // Kromozomun calculationdaki operatorsini ve sirasini tutan saha
    private int[] operators;

    // Yapici
    Chromosome(int[] _numbers, int[] _operators) {
        numbers = _numbers;
        operators = _operators;
    }

    /**
     * Bu kromozomun degerini calculateyip donduren metot
     *
     * @return calculation resultu
     */
    private int getDeger() {
        try {
            return NumberUtility.getInstance().getCalculationResult(numbers, operators);
        } catch (FractionDivideException kbe) {
            // Eger kesirli bolme varsa bu kromozom hatalidir
            // En dusuk deger olan 0'i dondurmelidir.
            return 0;
        } catch (EarlyConvergenceException sebe) {
            // Numberya erken ulastik
            // Pozitifini alalim
            // Bu numberdan sonraki numbersi atacagiz
            for (int i = sebe.getWhichOperator(); i < operators.length; i++) {
                operators[i] = NumberUtility.KULLANMA;
            }// Target numberya ulastik
            return NumberUtility.getInstance().getTargetNumber();
        }
    }

    int getNumber(int i) {
        return numbers[i];
    }

    int getOperator(int i) {
        return operators[i];
    }

    void setNumbers(int[] _numbers) {
        numbers = _numbers;
    }

    void setOperators(int[] _operators) {
        operators = _operators;
    }

    int fitness() {
        // 0' esit olunca en iyi result
        // 0'dan mutlak olarak uzakligi bu kromozomun uygunlugudur
        // Uygunlugu 0'a yakin olan kromozom daha uzak olan kromozomdan kotudur
        return java.lang.Math.abs(getDeger()
                - NumberUtility.getInstance().getTargetNumber());
    }

    void setNumber(int which, int number) {
        numbers[which] = number;
    }

    void setOperator(int which, int operator) {
        operators[which] = operator;
    }

    /**
     * Kromozomu ekrana yazdirmada kullanilan ve metin olarak ureten metot
     */
    public String toString() {
        return NumberUtility.getInstance().toString(numbers, operators)
                + " Value:" + getDeger() + " Fitness:" + fitness();
    }

    /**
     * Siralama operationinde kullanilan karsilastirma metotu
     */
    @Override
    public int compareTo(Chromosome o) {
        // Result 0 ise iki kromozom aynidir
        // Result >0 ise first kromozom ikincisinden kotudur
        // Result <0 ise first kromozom ikincisinden iyidir
        return fitness() - o.fitness();
    }

    /**
     * Bu metot bu kromozomun aynisinin farkli bir bellek alaninda
     * olusturulmasini sagliyor
     */
    Chromosome getClone() {
        return new Chromosome(Arrays.copyOf(numbers, numbers.length), Arrays.copyOf(operators, operators.length));
    }
}
