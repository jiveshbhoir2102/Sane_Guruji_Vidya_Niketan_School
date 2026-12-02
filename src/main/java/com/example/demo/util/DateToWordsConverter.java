/*
 * Decompiled with CFR 0.152.
 */
package com.example.demo.util;

import java.time.LocalDate;

public class DateToWordsConverter {
    private static final String[] NUMBERS = new String[]{"", "\u090f\u0915", "\u0926\u094b\u0928", "\u0924\u0940\u0928", "\u091a\u093e\u0930", "\u092a\u093e\u091a", "\u0938\u0939\u093e", "\u0938\u093e\u0924", "\u0906\u0920", "\u0928\u090a", "\u0926\u0939\u093e", "\u0905\u0915\u0930\u093e", "\u092c\u093e\u0930\u093e", "\u0924\u0947\u0930\u093e", "\u091a\u094c\u0926\u093e", "\u092a\u0902\u0927\u0930\u093e", "\u0938\u094b\u0933\u093e", "\u0938\u0924\u0930\u093e", "\u0905\u0920\u0930\u093e", "\u090f\u0915\u094b\u0923\u0940\u0938", "\u0935\u0940\u0938", "\u090f\u0915\u0935\u0940\u0938", "\u092c\u093e\u0935\u0940\u0938", "\u0924\u0947\u0935\u0940\u0938", "\u091a\u094b\u0935\u0940\u0938", "\u092a\u0902\u091a\u0935\u0940\u0938", "\u0938\u0935\u094d\u0935\u0940\u0938", "\u0938\u0924\u094d\u0924\u093e\u0935\u0940\u0938", "\u0905\u0920\u094d\u0920\u093e\u0935\u0940\u0938", "\u090f\u0915\u094b\u0923\u0924\u0940\u0938", "\u0924\u0940\u0938", "\u090f\u0915\u0924\u0940\u0938"};
    private static final String[] MONTHS = new String[]{"", "\u091c\u093e\u0928\u0947\u0935\u093e\u0930\u0940", "\u092b\u0947\u092c\u094d\u0930\u0941\u0935\u093e\u0930\u0940", "\u092e\u093e\u0930\u094d\u091a", "\u090f\u092a\u094d\u0930\u093f\u0932", "\u092e\u0947", "\u091c\u0942\u0928", "\u091c\u0941\u0932\u0948", "\u0911\u0917\u0938\u094d\u091f", "\u0938\u092a\u094d\u091f\u0947\u0902\u092c\u0930", "\u0911\u0915\u094d\u091f\u094b\u092c\u0930", "\u0928\u094b\u0935\u094d\u0939\u0947\u0902\u092c\u0930", "\u0921\u093f\u0938\u0947\u0902\u092c\u0930"};

    public static String convert(LocalDate date) {
        if (date == null) {
            return "";
        }
        int day = date.getDayOfMonth();
        int month = date.getMonthValue();
        int year = date.getYear();
        return NUMBERS[day] + " " + MONTHS[month] + " " + DateToWordsConverter.yearToWords(year);
    }

    private static String yearToWords(int year) {
        if (year >= 2000 && year <= 2030) {
            int remaining = year - 2000;
            if (remaining == 0) {
                return "\u0926\u094b\u0928 \u0939\u091c\u093e\u0930";
            }
            return "\u0926\u094b\u0928 \u0939\u091c\u093e\u0930 " + DateToWordsConverter.numberToWords(remaining);
        }
        return String.valueOf(year);
    }

    private static String numberToWords(int number) {
        if (number >= 1 && number <= 31) {
            return NUMBERS[number];
        }
        return String.valueOf(number);
    }
}
