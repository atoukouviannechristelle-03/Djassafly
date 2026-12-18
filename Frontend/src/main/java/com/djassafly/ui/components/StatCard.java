package com.djassafly.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.VBox;

public final class StatCard extends VBox {
    public StatCard(String label, String value, String detail) {
        setSpacing(4);
        setPadding(new Insets(14));
        setPrefHeight(100);
        getStyleClass().add("stat-card");

        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("stat-label");
        labelNode.setWrapText(true);
        Label valueNode = new Label(value);
        valueNode.getStyleClass().add("stat-value");
        valueNode.setTextOverrun(OverrunStyle.ELLIPSIS);
        Label detailNode = new Label(detail);
        detailNode.getStyleClass().add("stat-detail");
        detailNode.setWrapText(true);
        getChildren().addAll(labelNode, valueNode, detailNode);
    }
}
