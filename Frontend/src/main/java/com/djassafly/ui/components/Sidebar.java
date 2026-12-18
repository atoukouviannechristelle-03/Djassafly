package com.djassafly.ui.components;

import com.djassafly.ui.data.Role;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.theme.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.shape.Circle;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Sidebar extends BorderPane {
    private final SceneManager sceneManager;
    private final Role role;
    private final Route activeRoute;

    public Sidebar(SceneManager sceneManager, Role role, Route activeRoute) {
        this.sceneManager = sceneManager;
        this.role = role;
        this.activeRoute = activeRoute;
        setPrefWidth(Theme.SIDEBAR_WIDTH);
        setMinWidth(Theme.SIDEBAR_WIDTH);
        setMaxWidth(Theme.SIDEBAR_WIDTH);
        getStyleClass().add("sidebar");

        VBox top = new VBox(12);
        top.setPadding(new Insets(18));
        Label logo = new Label("DjassaFly");
        logo.getStyleClass().add("sidebar-logo");
        Label sectionLabel = new Label(role == Role.ADMIN ? "BACK-OFFICE"
                : role == Role.TRANSITAIRE ? "ESPACE TRANSITAIRE" : "MON ESPACE");
        sectionLabel.getStyleClass().add("sidebar-section");
        top.getChildren().addAll(logo, sectionLabel);

        VBox items = new VBox(4);
        items.setPadding(new Insets(6, 10, 10, 10));
        items.getChildren().addAll(createItems());
        ScrollPane itemScroll = new ScrollPane(items);
        itemScroll.setFitToWidth(true);
        itemScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        itemScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        itemScroll.getStyleClass().add("invisible-scroll");

        VBox menuContainer = new VBox();
        VBox.setVgrow(itemScroll, Priority.ALWAYS);
        menuContainer.getChildren().addAll(top, itemScroll);
        setCenter(menuContainer);

        VBox footer = new VBox(8);
        footer.setPadding(new Insets(14));
        footer.getStyleClass().add("sidebar-footer");
        HBox profile = new HBox(8);
        profile.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label("A");
        avatar.getStyleClass().add("avatar");
        Label name = new Label("Compte actif");
        name.getStyleClass().add("sidebar-profile-name");
        profile.getChildren().addAll(avatar, name);
        Button logout = new Button("Déconnexion");
        logout.getStyleClass().add("sidebar-logout");
        logout.setOnAction(event -> sceneManager.logout());
        footer.getChildren().addAll(profile, logout);
        setBottom(footer);
    }

    private Map<String, Route> menuForRole() {
        Map<String, Route> items = new LinkedHashMap<>();
        if (role == Role.ADMIN) {
            items.put("Commandes", Route.ADMIN_DASHBOARD);
        } else if (role == Role.TRANSITAIRE) {
            items.put("Tableau logistique", Route.TRANSITAIRE_DASHBOARD);
            items.put("Colis à acheter", Route.TRANSITAIRE_BUY);
            items.put("Réception Entrepôt", Route.TRANSITAIRE_RECEIVE);
            items.put("Expéditions & Vols", Route.TRANSITAIRE_SHIP);
            items.put("Livraisons Abidjan", Route.TRANSITAIRE_DELIVERIES);
            items.put("Calcul Poids & Transport", Route.TRANSITAIRE_CALCULATE);
            items.put("Historique & CMR", Route.TRANSITAIRE_HISTORY);
            items.put("Support & Admin", Route.TRANSITAIRE_SUPPORT);
        } else {
            items.put("Accueil", Route.CLIENT_HOME);
            items.put("Nouvelle commande", Route.CLIENT_NEW_ORDER);
            items.put("Mon panier", Route.CLIENT_CART);
            items.put("Paiement", Route.CLIENT_PAYMENT);
            items.put("Mes commandes", Route.CLIENT_TRACKING);
            items.put("Notifications", Route.CLIENT_NOTIFICATIONS);
            items.put("Mon profil", Route.CLIENT_PROFILE);
        }
        return items;
    }

    private Button[] createItems() {
        return menuForRole().entrySet().stream().map(entry -> {
            Button button = new Button(entry.getKey());
            button.getStyleClass().add("sidebar-item");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> sceneManager.show(entry.getValue()));
            Circle dot = new Circle(5);
            dot.getStyleClass().add("sidebar-dot");
            button.setGraphic(dot);
            if (entry.getValue() == activeRoute) {
                button.getStyleClass().add("active");
            }
            return button;
        }).toArray(Button[]::new);
    }
}
