package com.example.personalledger.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    private FormatUtils() {}

    public static String money(double value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.CHINA);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return "¥" + format.format(value);
    }

    public static String date(long time) {
        return DATE_FORMAT.format(new Date(time));
    }

    public static String emoji(String category) {
        switch (category) {
            case "餐饮": return "🍜";
            case "购物": return "🛍";
            case "交通": return "🚌";
            case "娱乐": return "🎮";
            default: return "🧾";
        }
    }
}
