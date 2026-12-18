package com.djassafly.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public final class DataTableCard<T> extends VBox {
    public DataTableCard(String title, TableView<T> table) {
        super(10);
        getStyleClass().add("card");
        setPadding(new Insets(16));
        Label titleNode = new Label(title);
        titleNode.getStyleClass().add("card-title");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(48);
        table.setPrefHeight(288);
        getChildren().addAll(titleNode, table);
    }
}
