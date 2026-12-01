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
package oneoperation.exception;

/**
 * Bu istisna calculation operationinde calculation operationi tum numbers icin yapilmadan
 * once target numberya ulasilmasi durumunda kullaniliyor
 */
public class EarlyConvergenceException extends Exception {
    private static final long serialVersionUID = 1L;

    // Which operatorde target numberya ulastik
    private final int whichOperator;

    public EarlyConvergenceException(int whichOperator) {
        super();
        this.whichOperator = whichOperator;
    }

    public int getWhichOperator() {
        return this.whichOperator;
    }
}
