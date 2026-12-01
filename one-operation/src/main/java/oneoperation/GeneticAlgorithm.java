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

import oneoperation.utility.NumberUtility;

import java.util.Arrays;

/**
 * Genetik calculation operationlerinin yapildigi ve singleton tasarim deseni ile
 * gerceklestirilmis sinif, bu sinifta sadece bir metot (calculate(int[],int))
 * disaridan erisilebiliyor (elbette ayrica getInstance() metodu ornek olusturup
 * donduruyor)
 * <p>
 * Her bir Kromozom bir individualdir.
 */
class GeneticAlgorithm {

    // Singleton nesnemiz
    private static GeneticAlgorithm instance = null;

    /**
     * dis erisime kapali yapici
     */
    private GeneticAlgorithm() {

    }

    /**
     * Singleton sinifin ornegini donduren metot
     *
     * @return sinifin tek ornegi
     */
    static GeneticAlgorithm getInstance() {
        if (instance == null) {
            instance = new GeneticAlgorithm();
        }
        return instance;
    }

    /**
     * Disaridan erisilebilen yegane metot Bu metodun amaci kendisine parametre
     * olarak verilen calculation numbersini genetik algoritmada isletip target
     * numbersina en yakin cozumu bulmak ve bu cozumu cagiran yere dondurmektir.
     *
     * @param numbers   Calculationda kullanilacak olan numbers
     * @param targetNumber Ulasmak istedigimiz number
     * @return En iyi cozum
     */
    Chromosome calculate(int[] numbers, int targetNumber) {
        // FIX Uygun sezgilerle ve incelemeyle ise yaradigi bulundu
        // artik 1. generation disindaki durumlarda da bulunabiliyor

        // First olarak number aracimizi firstliyoruz
        // Bu arac numbersla ilgili bir cok operationi yapiyor
        NumberUtility.getInstance().initialize(numbers, targetNumber);
        // 1000 individualden olusan random genlere sahip individuallerden
        // olusan population olusturuluyor
        Chromosome[] population = randomPopulationOlustur(1000);

        // generation sayacimiz
        int generation = 0;

        // Populationu fitnesslarina gore (azalan sirada) siraliyoruz
        Arrays.sort(population);

        // Siralama operationi sonunda en iyi individualimiz en uygun individualimizdir
        // bu da first individualdir
        Chromosome best = population[0].getClone();

        // ne kadar surdugunu tutacagiz
        long start = System.currentTimeMillis();

        // Genetik calculationyi 1000 generation icin yapacagiz
        while (generation < 1000) {
            // generation sayacini arttiralim
            generation++;

            // populationda crossoverma yapalim
            population = crossover(population);
            // populationda mutation yapalim
            population = mutation(population);

            // Populationu fitnesslarina gore (azalan sirada) siraliyoruz
            Arrays.sort(population);

            // Eger elimizde target numberyi tam olarak veren bir individual varsa
            // en iyi result odur ve genetik calculationya gerek yoktur
            // hemen en iyi kromozomu dondurebiliriz
            Chromosome tamResult = tamResult(population);
            if (tamResult != null) {
                best = tamResult;
                break;
            }

            // Eger yeni populationdaki en uygun individual elimizdeki en iyi individualden
            // daha uygun ise en iyi individuali yeni populationdaki en uygun individualle
            // degistiriyoruz
            if (best.compareTo(population[0]) > 0) {
                best = population[0].getClone();
            }
            // En iyi individualimiz tam result ise cikiyoruz
            if (tamResultmu(best)) {
                break;
            }
        }
        // Genetik calculation ile ilgili bilgileri verelim
        System.out.println("GENERATION:" + generation + " ELAPSED:"
                + (System.currentTimeMillis() - start) + " ms" + " BEST:"
                + best);
        // En iyi resultumuzu dondurelim
        return best;
    }

    /**
     * Girdi olarak verilen populationdaki individualler arasinda target numberyi tam olarak
     * veren individual varsa result olarak dondurelecek, yoksa null dondurelecek
     *
     * @param population kontrol edilecek olan population
     * @return tam result varsa ilgili individual, yoksa null
     */
    private Chromosome tamResult(Chromosome[] population) {
        for (Chromosome chromosome : population) {
            if (tamResultmu(chromosome)) {
                return chromosome;
            }
        }
        return null;
    }

    /**
     * Girdi olarak verilen individualin tam result uretip uretmedigini kontrol eden
     * metot
     *
     * @param individual kontrol edilecek olan individual
     * @return tam result ise true, degilse false
     */
    private boolean tamResultmu(Chromosome individual) {
        // Eger bir individual tam result uretiyorsa uygunlugu 0 olacaktir
        return individual.fitness() == 0;
    }

    /**
     * Asagidaki metod mutation operationini population uzerinde uygular
     */
    private Chromosome[] mutation(Chromosome[] population) {
        for (int i = 0; i < population.length; i++) {
            try {
                Chromosome individual = population[i].getClone();
                // Number Mutationu
                boolean mutation = false;
                // Populationun sadece %2'sinde number mutationu oluyor
                if (NumberUtility.getInstance().nextFloat() < 0.2) {
                    numberMutation(individual);
                    mutation = true;
                }
                // Operator mutationu
                // Populationun sadece %1'inde operator mutationu oluyor
                if (NumberUtility.getInstance().nextFloat() < 0.1) {
                    operatorMutation(individual);
                    mutation = true;
                }
                // sadece daha iyi mutationlari saklayalim
                // Eger bir mutation daha kotu ise saklanmiyor
                if (mutation) {
                    if (individual.fitness() < population[i].fitness()) {
                        population[i] = individual;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        // Degisen population donduruluyor
        return population;
    }

    /**
     * Numbers arasindaki mutation operationi
     */
    private void numberMutation(Chromosome individual) {
        // Random iki number secilip yerleri degistiriliyor
        int birinci = NumberUtility.getInstance().nextInt(6);
        int ikinci = NumberUtility.getInstance().nextInt(6);
        int temp = individual.getNumber(birinci);
        individual.setNumber(birinci, individual.getNumber(ikinci));
        individual.setNumber(ikinci, temp);
    }

    /**
     * Parametreler arasindaki mutation
     */
    private void operatorMutation(Chromosome individual) {
        // Random iki parametre secilip yerleri degistiriliyor
        int birinci = NumberUtility.getInstance().nextInt(5);
        int ikinci = NumberUtility.getInstance().nextInt(5);
        int temp = individual.getOperator(birinci);
        individual.setOperator(birinci, individual.getOperator(ikinci));
        individual.setOperator(ikinci, temp);
    }

    /**
     * Asagidaki metod population uzerinde crossoverma operationini uygular
     */
    private Chromosome[] crossover(Chromosome[] population) {
        for (int i = 0; i < population.length - 1; i++) {
            try {
                // Populationun sadece %90'i uzerinde crossoverma yapiliyor
                if (NumberUtility.getInstance().nextFloat() < 0.9) {
                    // Sadece population[i] degistiriliyor
                    // pair(population[i], population[i + 1]);
                    // pairmenin yapilacagi ikinci individual random seciliyor
                    pair(population[i], population[NumberUtility.getInstance().nextInt(
                            population.length)]);
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        // Degisen populationu dondur
        return population;
    }

    /**
     * Iki individual arasinda crossovermayi yapan metot
     *
     * @param first    birinci (degisecek olan) individual
     * @param ikinci crossoverma yardimcisi individual
     */
    private void pair(Chromosome first, Chromosome ikinci) {

        // Crossoverma resultlarini saklamak icin
        int[] yeniNumbers = new int[6];
        int[] yeniOperators = new int[5];

        // Numbers crossovernsin
        for (int i = 0; i < 6; i++) {
            // Uniform (bir,iki,bir,iki,bir,iki)
            if (i % 2 == 0) {
                yeniNumbers[i] = first.getNumber(i);
            } else {
                yeniNumbers[i] = ikinci.getNumber(i);
            }
        }
        // Degisecek individualin numbersini yeni numbers olarak atiyoruz
        first.setNumbers(duzeltme(yeniNumbers));

        // Operators crossovernsin
        for (int i = 0; i < 5; i++) {
            // uniform (bir,iki,bir,iki,bir)
            if (i % 2 == 0) {
                yeniOperators[i] = first.getOperator(i);
            } else {
                yeniOperators[i] = ikinci.getOperator(i);
            }
        }
        // Degisecek individualin operatorsini yeni operators olarak atiyoruz
        first.setOperators(duzeltme(yeniOperators));
    }

    /**
     * Crossoverma resultunda bozuk kromozomlar olusabilir bunu onlemek icin
     * tekrar eden numbersi kaldirmak, yerine hic kullanilmayan numbersi koymak
     * icin bu metot kullaniliyor Ornek
     * <p>
     * Individual1 : 1 0 3 4 5 2
     * <p>
     * Individual2 : 0 1 2 5 3 4
     * <p>
     * CrossovermaResultuIndividual1 : 1 1 3 5 5 4
     * <p>
     * DuzeltmeResultuIndividual1 : 1 0 3 5 2 4 (ikinci 1 yerine olmayan en kucuk 0,
     * ikinci 5 yerine olmayan en kucuk iki koyuldu)
     *
     * @param genes bozuk genler
     * @return duzeltilmis genler
     */
    private int[] duzeltme(int[] genes) {
        int boyut = genes.length;
        boolean[] var = new boolean[boyut];

        for (int i = 0; i < boyut; i++) {
            if (var[genes[i]]) {
                genes[i] = varolmayan(var);
            }

            var[genes[i]] = true;
        }

        return genes;
    }

    /**
     * Kromozomda bulunmayan en kucuk geni dondurur
     *
     * @return olmayan en kucuk gen
     */
    private int varolmayan(boolean[] genesStatus) {
        for (int i = 0; i < genesStatus.length; i++) {
            if (!genesStatus[i]) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Parametre olarak girilen individual numbersi kadar random genlere sahip population
     * olusturulur ve dondurulur
     *
     * @param populationBuyuklugu populationdaki individual numbersi
     * @return olusturulan population
     */
    private Chromosome[] randomPopulationOlustur(int populationBuyuklugu) {
        Chromosome[] population = new Chromosome[populationBuyuklugu];
        for (int i = 0; i < populationBuyuklugu; i++) {
            population[i] = new Chromosome(NumberUtility.getInstance()
                    .getRandomNumbers(), NumberUtility.getInstance()
                    .getRandomOperators());
        }
        return population;
    }
}
