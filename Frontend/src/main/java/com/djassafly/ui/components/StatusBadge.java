package com.djassafly.ui.components;

import javafx.scene.control.Label;

public final class StatusBadge extends Label {
    public StatusBadge(String status) {
        super(labelFor(status));
        getStyleClass().addAll("status-badge", styleFor(status));
    }

    private static String labelFor(String status) {
        return switch (status) {
            case "PANIER" -> "PANIER";
            case "PAYEE" -> "PAYÉE";
            case "ACHETEE" -> "ACHETÉE";
            case "RECUE_ENTREPOT" -> "ENTREPÔT";
            case "EXPEDIEE" -> "EXPÉDIÉE";
            case "ARRIVEE" -> "ARRIVÉE";
            default -> status;
        };
    }

    private static String styleFor(String status) {
        return switch (status) {
            case "PANIER" -> "b-panier";
            case "PAYEE" -> "b-payee";
            case "ACHETEE" -> "b-achetee";
            case "RECUE_ENTREPOT" -> "b-entrepot";
            case "EXPEDIEE" -> "b-expediee";
            case "ARRIVEE" -> "b-arrivee";
            default -> "b-panier";
        };
    }
}
