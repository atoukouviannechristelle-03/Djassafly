package com.djassafly.ui.components;

import com.djassafly.ui.data.Session;
import com.djassafly.ui.theme.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TopBar extends HBox {
    public TopBar(String title) {
        setPrefHeight(Theme.TOP_BAR_HEIGHT);
        setMinHeight(Theme.TOP_BAR_HEIGHT);
        setMaxHeight(Theme.TOP_BAR_HEIGHT);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);
        setPadding(new Insets(10, 18, 10, 18));
        getStyleClass().add("top-bar");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("top-bar-title");
        titleLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField search = new TextField();
        search.setPromptText("Rechercher...");
        search.setMinWidth(180);
        search.setMaxWidth(360);
        search.setPrefWidth(280);

        Label bell = new Label("🔔");
        bell.getStyleClass().add("top-bar-icon");
        Label date = new Label(LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH)));
        date.getStyleClass().add("top-bar-date");
        Label profile = new Label(Session.get().getDisplayName() == null
                ? "Profil" : Session.get().getDisplayName());
        profile.getStyleClass().add("top-bar-profile");
        profile.setTextOverrun(OverrunStyle.ELLIPSIS);
        getChildren().addAll(titleLabel, spacer, search, bell, date, profile);
    }
}
