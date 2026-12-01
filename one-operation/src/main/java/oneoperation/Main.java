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

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;

/**
 * Bu sinifin temel goreve uygulamayi baslatmak ve ilgili grafiksel arayuz
 * bilesenlerini hazirlayip yuklemek ayrica kullanici etkilesimini saglayarak
 * genetik algoritmanin tetiklenmesi gorevini de gerceklestirmektedir.
 */
public class Main extends JFrame {

    // Calculationda kullanilacak olan numbers
    private JFormattedTextField txtNumber1;
    private JFormattedTextField txtNumber2;
    private JFormattedTextField txtNumber3;
    private JFormattedTextField txtNumber4;
    private JFormattedTextField txtNumber5;
    private JFormattedTextField txtNumber6;
    // Ulasilmasi gereken target number
    private JFormattedTextField txtTargetNumber;
    // Cozumun yazilacagi etiket
    private JLabel lblCozum;

    /**
     * yapici metot
     */
    private Main() {
        super();
        initialize();
    }

    /**
     * Uygulamayi baslatan ana metot
     */
    public static void main(String[] args) {
        new Main().setVisible(true);
    }

    /**
     * Grafiksel arayuz bilesenlerini olusturup pencereye ekleme isini yapan
     * metot
     */
    private void initialize() {
        this.setSize(395, 110);
        this.setTitle("One Operation");
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        this.getContentPane().setLayout(null);

        // Numbers arayuze ekleniyor
        this.getContentPane().add(
                createLabel("SAYILAR:", new Rectangle(0, 0, 100, 25)));
        try {
            // Sadece iki basamak kabul eden bicimlendirici
            MaskFormatter ikiBasamak = new MaskFormatter("##");
            // Sadece uc basamak kabul eden bicimlendirici
            MaskFormatter ucBasamak = new MaskFormatter("###");

            // Metin alanlari bicimli metin alani olarak yaratiliyor
            // veri giris hatalarini onlemeye runningiyoruz
            txtNumber1 = new JFormattedTextField(ikiBasamak);
            txtNumber1.setBounds(new Rectangle(100, 0, 30, 25));
            this.getContentPane().add(txtNumber1);
            txtNumber2 = new JFormattedTextField(ikiBasamak);
            txtNumber2.setBounds(new Rectangle(130, 0, 30, 25));
            this.getContentPane().add(txtNumber2);
            txtNumber3 = new JFormattedTextField(ikiBasamak);
            txtNumber3.setBounds(new Rectangle(160, 0, 30, 25));
            this.getContentPane().add(txtNumber3);
            txtNumber4 = new JFormattedTextField(ikiBasamak);
            txtNumber4.setBounds(new Rectangle(190, 0, 30, 25));
            this.getContentPane().add(txtNumber4);
            txtNumber5 = new JFormattedTextField(ikiBasamak);
            txtNumber5.setBounds(new Rectangle(220, 0, 30, 25));
            this.getContentPane().add(txtNumber5);
            txtNumber6 = new JFormattedTextField(ucBasamak);
            txtNumber6.setBounds(new Rectangle(250, 0, 30, 25));
            this.getContentPane().add(txtNumber6);
            // Target Number arayuze ekleniyor
            this.getContentPane().add(
                    createLabel("HEDEF SAYI:", new Rectangle(0, 25, 100, 25)));
            txtTargetNumber = new JFormattedTextField(ucBasamak);
            txtTargetNumber.setBounds(100, 25, 30, 25);
            this.getContentPane().add(txtTargetNumber);
            // Dugmeler ekleniyor
            this.getContentPane().add(getBtnRandomNumber());
            this.getContentPane().add(getBtnRandomTargetNumber());
            this.getContentPane().add(getBtnCalculationla());
            // Result ekleniyor
            lblCozum = new JLabel();
            lblCozum.setBounds(0, 50, 300, 25);
            this.getContentPane().add(lblCozum);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Bu metodun amaci target numberyi 100-999 arasinda random uretip ilgili
     * metin alanina yazma operationini tetikleyen dugme nesnesini olusturmak
     */
    private JButton getBtnRandomTargetNumber() {
        JButton btn = new JButton("RASTGELE");
        // alt+r'de dugmeyi tetikleyecek
        btn.setMnemonic('r');
        btn.setBounds(130, 25, 125, 25);
        btn.addActionListener(e -> {
            // 100 ile 999 arasinda number uretip target number metin alanina
            // yaziyoruz
            txtTargetNumber.setText(""
                    + (NumberUtility.getInstance().nextInt(1000) + 100));
        });
        return btn;
    }

    /**
     * Bu metodun amaci calculationda kullanilacak 6 numberyi random uretip ilgili
     * metin alanina yazma operationini tetikleyen dugme nesnesini olusturmak
     */
    private JButton getBtnRandomNumber() {
        JButton btn = new JButton("RASTGELE");
        // alt+s'de dugmeyi tetikliyor
        btn.setMnemonic('s');
        btn.setBounds(280, 0, 100, 25);
        btn.addActionListener(e -> randomNumbersiUret());
        return btn;
    }

    /**
     * Bu metot tum veriler girildikten sonra verilere dayanarak genetik
     * calculation operationini baslatacak olan dugmeyi yaratip donduren metottur.
     */
    private JButton getBtnCalculationla() {
        JButton btn = new JButton("HESAPLA");
        // alt+h'de dugmeyi tetikliyor
        btn.setMnemonic('h');
        btn.setBounds(255, 25, 125, 25);
        btn.addActionListener(e -> calculate());
        return btn;
    }

    /**
     * Metin alanindaki numbersi okuyarak genetik calculation sinifindaki ilgili
     * metodu cagiran ve calculation resultunu result etiketine yazan metot
     */
    private void calculate() {
        // Calculation numbersini okuyalim
        int number1 = Integer.parseInt(txtNumber1.getText());
        int number2 = Integer.parseInt(txtNumber2.getText());
        int number3 = Integer.parseInt(txtNumber3.getText());
        int number4 = Integer.parseInt(txtNumber4.getText());
        int number5 = Integer.parseInt(txtNumber5.getText());
        int number6 = Integer.parseInt(txtNumber6.getText());
        // Target numberyi okuyalim
        int targetNumber = Integer.parseInt(txtTargetNumber.getText());
        // Bosu bosuna calculation yapmamak icin asagidaki kontrolu yapiyoruz
        if ((number1 * number2 * number3 * number4 * number5 * number6) < targetNumber) {
            JOptionPane.showMessageDialog(this,
                    "The target number cannot be produced with these numbers!", "NO RESULT",
                    JOptionPane.ERROR_MESSAGE);
        } else {
            // GenetikCalculation sinifinda elimizdeki numbersa gore
            // calculation yapip resultu cozum etiketine yazalim
            lblCozum.setText(""
                    + GeneticAlgorithm.getInstance().calculate(
                    new int[]{number1, number2, number3, number4, number5,
                            number6}, targetNumber));
        }
    }

    /**
     * Calculation numbersini random uretip ilgili metin alanlarina yazan metot
     */
    private void randomNumbersiUret() {
        // First 5 number 1 ile 9 arasinda (1 ve 9 dahil) herwhich bir number
        // olabilir
        txtNumber1.setText("0" + (NumberUtility.getInstance().nextInt(9) + 1));
        txtNumber2.setText("0" + (NumberUtility.getInstance().nextInt(9) + 1));
        txtNumber3.setText("0" + (NumberUtility.getInstance().nextInt(9) + 1));
        txtNumber4.setText("0" + (NumberUtility.getInstance().nextInt(9) + 1));
        txtNumber5.setText("0" + (NumberUtility.getInstance().nextInt(9) + 1));
        // 6. number 10-25-50-75 ve 100 olabilir
        int rnd = NumberUtility.getInstance().nextInt(5);
        if (rnd == 0) {
            txtNumber6.setText("010");
        } else {
            txtNumber6.setText("" + 25 * rnd);
        }
    }

    /**
     * Etiket yaratma operationini kolaylastiran metot
     */
    private JLabel createLabel(String label, Rectangle bounds) {
        JLabel jlabel = new JLabel(label);
        jlabel.setBounds(bounds);
        return jlabel;
    }
}
