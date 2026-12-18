package com.djassafly.ui.client;

import com.djassafly.ui.data.Facades;
import com.djassafly.ui.data.dto.ArticlePanier;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.nav.ScreenController;
import com.djassafly.ui.util.Fmt;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class ClientCartController extends ScreenController {
    private final SceneManager sceneManager;
    private final TableView<ArticlePanier> table = new TableView<>();
    private final Label messageArticle = new Label();
    private final Label messageRecap = new Label();
    private final Label totalArticles = new Label();
    private final Label fraisService = new Label();
    private final Label totalAPayer = new Label();
    private final Label compteur = new Label();

    private final TextField lien = new TextField();
    private final TextField nom = new TextField();
    private final TextField couleur = new TextField();
    private final TextField taille = new TextField();
    private final TextField prix = new TextField();
    private final TextField quantite = new TextField();

    public ClientCartController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @Override
    protected Route route() {
        return Route.CLIENT_CART;
    }

    @FXML
    @Override
    protected void initialize() {
        root.getStyleClass().add("cart-screen");
        root.getChildren().clear();

        VBox page = new VBox(18);
        page.setPadding(new Insets(24));
        page.getStyleClass().add("cart-page");

        Label title = new Label("Mon panier");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Collez le lien d'un article, choisissez taille et couleur — on s'occupe du reste.");
        subtitle.getStyleClass().add("page-subtitle");
        page.getChildren().addAll(title, subtitle);

        HBox columns = new HBox(18);
        VBox left = new VBox(18);
        HBox.setHgrow(left, Priority.ALWAYS);
        left.getChildren().addAll(createAddCard(), createCartCard());
        columns.getChildren().addAll(left, createSummaryCard());
        page.getChildren().add(columns);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        root.getChildren().add(scroll);
        rendre();
    }

    private VBox createAddCard() {
        VBox card = card("Ajouter un article");

        lien.setPromptText("https://exemple.ci/robe");
        nom.setPromptText("Robe");
        couleur.setPromptText("noire");
        taille.setPromptText("M");
        prix.setPromptText("125000");
        quantite.setText("1");

        card.getChildren().addAll(
                field("Lien du produit", lien),
                field("Nom de l'article", nom),
                twoFields(field("Couleur", couleur), field("Taille", taille)),
                twoFields(field("Prix unitaire (FCFA)", prix), field("Quantité", quantite)));

        Button add = new Button("+ Ajouter au panier");
        add.getStyleClass().addAll("djf-primary", "djf-full");
        add.setOnAction(event -> ajouter());
        messageArticle.getStyleClass().add("djf-message");
        card.getChildren().addAll(add, messageArticle);
        return card;
    }

    private VBox createCartCard() {
        VBox card = card("Articles du panier");
        compteur.getStyleClass().addAll("djf-count");

        HBox heading = (HBox) card.getChildren().get(0);
        heading.getChildren().add(compteur);

        TableColumn<ArticlePanier, String> article = new TableColumn<>("Article");
        article.setPrefWidth(210);
        article.setCellValueFactory(value -> new javafx.beans.property.SimpleStringProperty(value.getValue().nom()));
        article.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    ArticlePanier a = getTableView().getItems().get(getIndex());
                    VBox details = new VBox(2,
                            label(item, "djf-table-name"),
                            label(a.couleur() + " · " + a.taille(), "djf-table-detail"),
                            label(a.lien(), "djf-link"));
                    setGraphic(details);
                }
            }
        });

        TableColumn<ArticlePanier, String> unit = new TableColumn<>("Prix unitaire");
        unit.setPrefWidth(110);
        unit.setCellValueFactory(value -> new javafx.beans.property.SimpleStringProperty(
                Fmt.fcfa(value.getValue().prix())));

        TableColumn<ArticlePanier, String> qty = new TableColumn<>("Qté");
        qty.setPrefWidth(50);
        qty.setCellValueFactory(value -> new javafx.beans.property.SimpleStringProperty(
                Integer.toString(value.getValue().quantite())));

        TableColumn<ArticlePanier, String> total = new TableColumn<>("Total");
        total.setPrefWidth(110);
        total.setCellValueFactory(value -> new javafx.beans.property.SimpleStringProperty(
                Fmt.fcfa(value.getValue().prix() * value.getValue().quantite())));

        TableColumn<ArticlePanier, Void> remove = new TableColumn<>("");
        remove.setPrefWidth(38);
        remove.setCellFactory(col -> new TableCell<>() {
            private final Button button = new Button("✕");
            {
                button.getStyleClass().add("djf-remove");
                button.setOnAction(event -> {
                    int index = getIndex();
                    Facades.cart().retirer(index);
                    rendre();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : button);
            }
        });

        table.getColumns().setAll(article, unit, qty, total, remove);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(190);
        table.setPlaceholder(new Label("Votre panier est vide. Ajoutez un article avec le formulaire ci-dessus."));
        card.getChildren().add(table);
        return card;
    }

    private VBox createSummaryCard() {
        VBox card = card("Récapitulatif");
        card.getStyleClass().add("djf-summary");
        card.setPrefWidth(290);
        card.setMaxWidth(290);

        HBox articlesRow = recapRow("Total des articles", totalArticles);
        HBox feesRow = recapRow("Frais de service (10 % + 500 FCFA)", fraisService);
        HBox totalRow = recapRow("Total à payer", totalAPayer);
        totalRow.getStyleClass().add("djf-total-row");

        Button pay = new Button("Passer au paiement →");
        pay.getStyleClass().addAll("djf-primary", "djf-full");
        pay.setOnAction(event -> {
            if (Facades.cart().articles().isEmpty()) {
                setMessage(messageRecap, "Le panier est vide.", "error");
            } else {
                sceneManager.show(Route.CLIENT_PAYMENT);
            }
        });

        messageRecap.getStyleClass().add("djf-message");
        Label note = new Label("Les frais de service couvrent la prise en charge de votre commande : 10 % du total des articles + 500 FCFA.");
        note.setWrapText(true);
        note.getStyleClass().add("djf-note");
        card.getChildren().addAll(articlesRow, feesRow, totalRow, pay, messageRecap, note);
        return card;
    }

    private VBox card(String title) {
        VBox card = new VBox(12);
        card.getStyleClass().add("djf-card");
        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);
        heading.getStyleClass().add("djf-card-heading");
        Label label = new Label(title);
        label.getStyleClass().add("djf-card-title");
        HBox.setHgrow(label, Priority.ALWAYS);
        heading.getChildren().add(label);
        card.getChildren().add(heading);
        return card;
    }

    private VBox field(String label, TextField input) {
        VBox box = new VBox(6);
        Label text = new Label(label);
        text.getStyleClass().add("djf-field-label");
        box.getChildren().addAll(text, input);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private HBox twoFields(VBox first, VBox second) {
        HBox row = new HBox(12, first, second);
        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);
        return row;
    }

    private HBox recapRow(String name, Label value) {
        HBox row = new HBox();
        row.getStyleClass().add("djf-recap-row");
        Label key = new Label(name);
        HBox.setHgrow(key, Priority.ALWAYS);
        row.getChildren().addAll(key, value);
        return row;
    }

    private void ajouter() {
        if (nom.getText().trim().isEmpty()) {
            setMessage(messageArticle, "Renseigne le nom de l'article.", "error");
            return;
        }
        int price;
        try {
            price = Integer.parseInt(prix.getText().trim());
            if (price <= 0) throw new NumberFormatException();
        } catch (RuntimeException exception) {
            setMessage(messageArticle, "Indique un prix valide en FCFA (nombre entier positif).", "error");
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantite.getText().trim());
            if (quantity < 1) throw new NumberFormatException();
        } catch (RuntimeException exception) {
            setMessage(messageArticle, "La quantite doit etre au moins 1.", "error");
            return;
        }

        String name = nom.getText().trim();
        Facades.cart().ajouter(new ArticlePanier(lien.getText().trim(), name,
                couleur.getText().trim(), taille.getText().trim(), price, quantity));
        lien.clear();
        nom.clear();
        couleur.clear();
        taille.clear();
        prix.clear();
        quantite.setText("1");
        setMessage(messageArticle, name + " ajouté au panier.", "success");
        lien.requestFocus();
        rendre();
    }

    private void rendre() {
        table.setItems(FXCollections.observableArrayList(Facades.cart().articles()));
        int units = Facades.cart().articles().stream().mapToInt(ArticlePanier::quantite).sum();
        compteur.setText(units + (units > 1 ? " articles" : " article"));

        int articleTotal = Facades.cart().articles().stream()
                .mapToInt(a -> a.prix() * a.quantite()).sum();
        int fee = Facades.cart().articles().isEmpty()
                ? 0 : Facades.cart().fraisService(articleTotal);
        totalArticles.setText(Fmt.fcfa(articleTotal));
        fraisService.setText(Fmt.fcfa(fee));
        totalAPayer.setText(Fmt.fcfa(articleTotal + fee));
    }

    private void setMessage(Label label, String text, String type) {
        label.getStyleClass().removeAll("success", "error");
        label.getStyleClass().add(type);
        label.setText(text);
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }
}
