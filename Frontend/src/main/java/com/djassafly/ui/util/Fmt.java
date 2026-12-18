package com.djassafly.ui.util;

import java.util.Locale;

public final class Fmt {
    private Fmt() {}

    public static String fcfa(int montant) {
        return fcfa((long) montant);
    }

    public static String fcfa(long montant) {
        return String.format(Locale.ROOT, "%,d", montant).replace(',', '\u00a0') + " FCFA";
    }

    public static String methode(String code) {
        return switch (code) {
            case "WAVE" -> "Wave";
            case "ORANGE_MONEY" -> "Orange Money";
            case "MTN_MOMO" -> "MTN MoMo";
            case "CARTE" -> "Carte bancaire";
            default -> code;
        };
    }
}
