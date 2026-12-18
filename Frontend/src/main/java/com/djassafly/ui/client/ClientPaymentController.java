package com.djassafly.ui.client;

import com.djassafly.ui.data.Facades;
import com.djassafly.ui.data.dto.ArticlePanier;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.nav.ScreenController;
import com.djassafly.ui.util.Fmt;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class ClientPaymentController extends ScreenController {
    private final SceneManager sceneManager;
    private String selectedMethod;
    private final VBox paymentZone = new VBox(16);
    private final VBox confirmationZone = new VBox(16);

    public ClientPaymentController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @Override
    protected Route route() {
        return Route.CLIENT_PAYMENT;
    }

    @FXML
    @Override
    protected void initialize() {
        root.getChildren().clear();
        VBox page = new VBox(18);
        page.setPadding(new Insets(24));
        page.getStyleClass().add("payment-page");

        HBox header = new HBox();
        VBox titles = new VBox(4);
        Label title = new Label("Paiement");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Réglez votre commande en Mobile Money ou par carte bancaire.");
        subtitle.getStyleClass().add("page-subtitle");
        titles.getChildren().addAll(title, subtitle);
        HBox.setHgrow(titles, Priority.ALWAYS);
        Button back = new Button("← Retour au panier");
        back.getStyleClass().add("djf-secondary");
        back.setOnAction(event -> sceneManager.show(Route.CLIENT_CART));
        header.getChildren().addAll(titles, back);
        page.getChildren().add(header);

        HBox columns = new HBox(18);
        VBox left = createSummary();
        VBox right = new VBox();
        HBox.setHgrow(left, Priority.ALWAYS);
        right.setPrefWidth(380);
        right.setMaxWidth(380);
        right.getChildren().add(createPaymentCard());
        columns.getChildren().addAll(left, right);
        page.getChildren().add(columns);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        root.getChildren().add(scroll);
    }

    private VBox createSummary() {
        VBox card = card("Récapitulatif de la commande");
        var articles = Facades.cart().articles();
        if (articles.isEmpty()) {
            Label empty = new Label("Votre panier est vide : il n'y a rien à payer.");
            empty.setWrapText(true);
            empty.getStyleClass().add("djf-empty");
            Button add = new Button("← Ajouter des articles");
            add.getStyleClass().add("djf-link-button");
            add.setOnAction(event -> sceneManager.show(Route.CLIENT_CART));
            card.getChildren().addAll(empty, add);
            return card;
        }
        for (ArticlePanier article : articles) {
            HBox row = new HBox();
            Label name = new Label(article.nom() + " (" + article.couleur() + " · " + article.taille() + ") × " + article.quantite());
            name.getStyleClass().add("djf-payment-article");
            HBox.setHgrow(name, Priority.ALWAYS);
            Label amount = new Label(Fmt.fcfa(article.prix() * article.quantite()));
            amount.getStyleClass().add("djf-payment-amount");
            row.getChildren().addAll(name, amount);
            card.getChildren().add(row);
        }
        int articlesTotal = articles.stream().mapToInt(a -> a.prix() * a.quantite()).sum();
        int fee = Facades.cart().fraisService(articlesTotal);
        card.getChildren().addAll(
                recap("Total des articles", Fmt.fcfa(articlesTotal)),
                recap("Frais de service (10 % + 500 FCFA)", Fmt.fcfa(fee)),
                recap("Total à payer", Fmt.fcfa(articlesTotal + fee)));
        return card;
    }

    private VBox createPaymentCard() {
        VBox card = card("Moyen de paiement");
        HBox methods = new HBox(10);
        VBox first = new VBox(10);
        VBox second = new VBox(10);
        first.getChildren().addAll(
                paymentMethod("WAVE", "W", "Wave", "Mobile Money"),
                paymentMethod("MTN_MOMO", "M", "MTN MoMo", "Mobile Money"));
        second.getChildren().addAll(
                paymentMethod("ORANGE_MONEY", "OM", "Orange Money", "Mobile Money"),
                paymentMethod("CARTE", "Carte", "Carte bancaire", "Visa / Mastercard"));
        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);
        methods.getChildren().addAll(first, second);

        Label message = new Label();
        message.getStyleClass().add("djf-message");
        int articlesTotal = Facades.cart().articles().stream()
                .mapToInt(a -> a.prix() * a.quantite()).sum();
        int total = articlesTotal + (articlesTotal == 0 ? 0 : Facades.cart().fraisService(articlesTotal));
        Button pay = new Button(Facades.cart().articles().isEmpty() ? "Panier vide" : "Payer " + Fmt.fcfa(total));
        pay.getStyleClass().addAll("djf-primary", "djf-full");
        pay.setDisable(Facades.cart().articles().isEmpty());

        paymentZone.getChildren().setAll(methods, pay, message);
        Label note = new Label("Paiement simulé pour la maquette : aucune somme réelle n'est débitée.");
        note.setWrapText(true);
        note.getStyleClass().add("djf-note");
        card.getChildren().addAll(paymentZone, note);

        pay.setOnAction(event -> {
            if (selectedMethod == null) {
                message.getStyleClass().removeAll("error", "success");
                message.getStyleClass().add("error");
                message.setText("Choisis un moyen de paiement.");
                return;
            }
            pay.setDisable(true);
            pay.setText("Paiement en cours...");
            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    Thread.sleep(900);
                    return null;
                }
            };
            task.setOnSucceeded(event2 -> showConfirmation(card, selectedMethod, total));
            task.setOnFailed(event2 -> {
                pay.setDisable(false);
                pay.setText("Payer " + Fmt.fcfa(total));
                System.err.println("Erreur paiement simulé : " + task.getException());
            });
            new Thread(task, "paiement-djassafly").start();
        });
        return card;
    }

    private VBox paymentMethod(String code, String mark, String name, String detail) {
        VBox method = new VBox(2);
        method.getStyleClass().add("djf-payment-method");
        Label icon = new Label(mark);
        icon.getStyleClass().add("djf-payment-icon");
        Label title = new Label(name);
        title.getStyleClass().add("djf-payment-name");
        Label subtitle = new Label(detail);
        subtitle.getStyleClass().add("djf-payment-detail");
        method.getChildren().addAll(icon, title, subtitle);
        method.setOnMouseClicked(event -> selectMethod(method, code));
        method.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER") || event.getCode().toString().equals("SPACE")) {
                selectMethod(method, code);
            }
        });
        method.setFocusTraversable(true);
        return method;
    }

    private void selectMethod(VBox method, String code) {
        selectedMethod = code;
        paymentZone.lookupAll(".djf-payment-method").forEach(node ->
                node.getStyleClass().remove("selected"));
        method.getStyleClass().add("selected");
    }

    private void showConfirmation(VBox card, String method, int total) {
        card.getChildren().remove(paymentZone);
        confirmationZone.getChildren().clear();
        StackPane check = new StackPane(new Label("✓"));
        check.getStyleClass().add("djf-payment-check");
        Label title = new Label("Paiement réussi");
        title.getStyleClass().add("djf-confirm-title");
        Label text = new Label("Votre commande a bien été payée et passe au statut PAYEE.");
        text.setWrapText(true);
        text.setAlignment(Pos.CENTER);
        VBox receipt = card("Reçu");
        receipt.getChildren().addAll(
                recap("Montant payé", Fmt.fcfa(total)),
                recap("Méthode", methodLabel(method)),
                recap("Référence", "SIMU-" + System.currentTimeMillis()),
                recap("Statut du paiement", "REUSSI"),
                recap("Statut de la commande", "PAYEE"));
        Button orders = new Button("Voir mes commandes →");
        orders.getStyleClass().addAll("djf-primary", "djf-full");
        orders.setOnAction(event -> sceneManager.show(Route.CLIENT_TRACKING));
        confirmationZone.getChildren().addAll(check, title, text, receipt, orders);
        card.getChildren().add(confirmationZone);
    }

    private String methodLabel(String code) {
        return switch (code) {
            case "WAVE" -> "Wave";
            case "ORANGE_MONEY" -> "Orange Money";
            case "MTN_MOMO" -> "MTN MoMo";
            default -> "Carte bancaire";
        };
    }

    private VBox card(String title) {
        VBox card = new VBox(12);
        card.getStyleClass().add("djf-card");
        Label label = new Label(title);
        label.getStyleClass().add("djf-card-title");
        card.getChildren().add(label);
        return card;
    }

    private HBox recap(String name, String value) {
        HBox row = new HBox();
        row.getStyleClass().add("djf-recap-row");
        Label key = new Label(name);
        HBox.setHgrow(key, Priority.ALWAYS);
        row.getChildren().addAll(key, new Label(value));
        return row;
    }
}
