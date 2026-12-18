package com.djassafly.ui.nav;

import com.djassafly.ui.components.StatCard;
import com.djassafly.ui.util.Fmt;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public final class ScreenFactory {
    private ScreenFactory() {
    }

    public static Node create(Route route) {
        VBox page = new VBox(16);
        page.setPadding(new Insets(20));
        page.getStyleClass().add("page");

        Label title = new Label(titleFor(route));
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Vue adaptée à une fenêtre fixe de 1100 × 680.");
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setWrapText(true);
        page.getChildren().addAll(title, subtitle);

        if (route == Route.ADMIN_DASHBOARD
                || route == Route.TRANSITAIRE_DASHBOARD
                || route == Route.CLIENT_HOME) {
            page.getChildren().add(createStatRow(route));
            page.getChildren().add(createTableAndPanel(route));
        } else {
            page.getChildren().add(createRouteContent(route));
        }
        return page;
    }

    private static HBox createStatRow(Route route) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        List<StatCard> cards = route == Route.ADMIN_DASHBOARD
                ? List.of(
                new StatCard("Total commandes", "1 248", "+12 % cette semaine"),
                new StatCard("Devis à valider", "24", "En attente"),
                new StatCard("Paiements Mobile Money", "18,4 M", "Wave, MTN, Orange"),
                new StatCard("Colis en transit", "82", "5 nouveaux aujourd'hui"))
                : route == Route.TRANSITAIRE_DASHBOARD
                ? List.of(
                new StatCard("Colis à acheter", "18", "Étape 2"),
                new StatCard("Reçus Entrepôt", "42", "Étape 3"),
                new StatCard("En expédition", "27", "Vol AF 702"),
                new StatCard("Arrivés à livrer", "12", "Étape 5"))
                : List.of(
                new StatCard("Commandes", "6", "2 en cours"),
                new StatCard("Articles", "14", "3 dans le panier"),
                new StatCard("Paiements", "3", "Tout est à jour"),
                new StatCard("Notifications", "5", "2 non lues"));
        cards.forEach(card -> {
            HBox.setHgrow(card, Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
        });
        row.getChildren().addAll(cards);
        return row;
    }

    private static HBox createTableAndPanel(Route route) {
        HBox layout = new HBox(16);
        layout.setAlignment(Pos.TOP_LEFT);

        VBox tableCard = new VBox(10);
        tableCard.getStyleClass().add("card");
        tableCard.setPadding(new Insets(16));
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        Label tableTitle = new Label(route == Route.TRANSITAIRE_DASHBOARD
                ? "Suivi et traitement des colis"
                : "Dernières commandes");
        tableTitle.getStyleClass().add("card-title");
        tableCard.getChildren().addAll(tableTitle, createTable());

        VBox right = new VBox(12);
        right.setPrefWidth(280);
        right.setMinWidth(280);
        right.setMaxWidth(280);
        right.getStyleClass().add("card");
        right.setPadding(new Insets(16));
        Label rightTitle = new Label(route == Route.TRANSITAIRE_DASHBOARD
                ? "Traitement Colis #DF-1048"
                : "Actions rapides & Configuration");
        rightTitle.getStyleClass().add("card-title");
        right.getChildren().add(rightTitle);
        if (route == Route.TRANSITAIRE_DASHBOARD) {
            right.getChildren().addAll(
                    new Label("Robe été — Shein"),
                    new Label("Awa Koné — Cocody"),
                    field("Poids réel (kg)"),
                    new Label("Frais calculés : 12 000 FCFA/kg"),
                    new Label("Étape : Reçue à l'entrepôt"),
                    new Label("Vol : Cargo AF 702 - 16/12"),
                    createActionButton("Mettre à jour & Notifier"));
        } else {
            right.getChildren().addAll(
                    new Label("Taux & Commission"),
                    new Label("Commission : 10 %"),
                    new Label("Frais fixes : 5 000 FCFA"),
                    createActionButton("Modifier"),
                    new Label("Transitaires actifs"),
                    new Label("Paris Cargo — 42 colis"),
                    createActionButton("Nouveau devis"),
                    createActionButton("Notifier transitaire"),
                    createActionButton("Rapport financier"));
        }

        layout.getChildren().addAll(tableCard, right);
        return layout;
    }

    private static Node createRouteContent(Route route) {
        return switch (route) {
            case ADMIN_ORDERS -> createAdminOrders();
            case ADMIN_PAYMENTS -> createPayments();
            case ADMIN_TRANSITAIRES -> createTransitaires();
            case ADMIN_CLIENTS -> createTableCard("Liste des clients",
                    List.of("Nom", "E-mail", "Téléphone", "Commandes", "Inscription"),
                    List.of(
                            List.of("Awa Koné", "awa@example.com", "+225 01 02 03",
                                    "8", "10/11/2026"),
                            List.of("Moussa Traoré", "moussa@example.com", "+225 04 05 06",
                                    "5", "18/10/2026")));
            case ADMIN_RATES -> createRatesForm();
            case ADMIN_SETTINGS -> createProfileForm("Profil administrateur");
            case TRANSITAIRE_BUY -> createTableCard("Colis à acheter",
                    List.of("N°", "Source / Article", "Client", "Prix EUR", "Étape"),
                    List.of(
                            List.of("DF-1048", "Shein — Robe été", "Awa Koné",
                                    "48 EUR", "2. À acheter"),
                            List.of("DF-1047", "Amazon — Casque", "Moussa Traoré",
                                    "64 EUR", "2. À acheter")));
            case TRANSITAIRE_RECEIVE -> createTableCard("Réception entrepôt",
                    List.of("N°", "Article", "Client", "Poids", "Statut"),
                    List.of(
                            List.of("DF-1046", "Chaussures", "Kadia Diallo",
                                    "3,2 kg", "À réceptionner"),
                            List.of("DF-1045", "Sac de voyage", "Awa Koné",
                                    "5,8 kg", "Reçu")));
            case TRANSITAIRE_SHIP -> createTableCard("Expéditions & vols",
                    List.of("Vol", "Destination", "Colis", "Départ", "Statut"),
                    List.of(
                            List.of("AF 702", "Abidjan", "12", "16/12", "Programmé"),
                            List.of("AF 718", "Abidjan", "8", "21/12", "Préparation")));
            case TRANSITAIRE_DELIVERIES -> createTableCard("Livraisons Abidjan",
                    List.of("N°", "Client", "Ville", "Téléphone", "Statut"),
                    List.of(
                            List.of("DF-1042", "Awa Koné", "Cocody", "+225 01",
                                    "À livrer"),
                            List.of("DF-1041", "Moussa Traoré", "Yopougon", "+225 02",
                                    "Livré")));
            case TRANSITAIRE_CALCULATE -> createWeightCalculator();
            case TRANSITAIRE_HISTORY -> createTableCard("Historique & CMR",
                    List.of("CMR", "N° commande", "Vol", "Date", "Statut"),
                    List.of(
                            List.of("CMR-812", "DF-1038", "AF 702", "11/12",
                                    "Archivé"),
                            List.of("CMR-811", "DF-1037", "AF 718", "05/12",
                                    "Archivé")));
            case TRANSITAIRE_SUPPORT -> createSupportForm();
            case CLIENT_NEW_ORDER -> createNewOrder();
            case CLIENT_CART -> createCart();
            case CLIENT_PAYMENT -> createPayment();
            case CLIENT_TRACKING -> createTracking();
            case CLIENT_NOTIFICATIONS -> createNotifications();
            case CLIENT_PROFILE -> createProfileForm("Mon profil");
            default -> createTableCard("Contenu", List.of("Écran", "Statut"),
                    List.of(List.of(route.name(), "Disponible")));
        };
    }

    private static VBox createAdminOrders() {
        VBox card = createCard("Commandes & devis");
        HBox filters = new HBox(10);
        TextField search = new TextField();
        search.setPromptText("Rechercher une commande...");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("Tous les statuts", "À valider", "Payée", "En transit");
        status.getSelectionModel().selectFirst();
        filters.getChildren().addAll(search, status);
        card.getChildren().addAll(filters, createTable(
                List.of("N°", "Client", "Source / Article", "Total", "Statut", "Actions"),
                List.of(
                        List.of("DF-1048", "Awa Koné", "Shein — Robe été",
                                "54 000 FCFA", "À valider", "Valider"),
                        List.of("DF-1047", "Moussa Traoré", "Amazon — Casque",
                                "78 000 FCFA", "Payée", "Détails"))));
        return card;
    }

    private static VBox createTransitaires() {
        VBox card = createCard("Transitaires & logistique");
        Button add = new Button("+ Ajouter un transitaire");
        add.getStyleClass().add("primary-button");
        add.setOnAction(event -> showTransitaireDialog(add));
        card.getChildren().addAll(add, createTable(
                List.of("Entreprise", "Responsable", "E-mail", "Entrepôt", "Colis", "État"),
                List.of(
                        List.of("Paris Cargo", "Jean Dupont", "jean@pariscargo.fr",
                                "Hub Paris - CDG", "42", "Actif"),
                        List.of("Africa Transit", "Marie Koné", "marie@africa.fr",
                                "Abidjan", "18", "Actif"))));
        return card;
    }

    private static void showTransitaireDialog(Button source) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(source.getScene().getWindow());
        dialog.setTitle("Ajouter un transitaire");
        dialog.setResizable(false);
        dialog.getDialogPane().setPrefWidth(480);
        dialog.getDialogPane().setMaxWidth(480);
        dialog.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        VBox form = new VBox(10);
        form.setPadding(new Insets(16));
        TextField firstName = field("Prénom");
        TextField lastName = field("Nom");
        TextField email = field("E-mail");
        TextField phone = field("Téléphone");
        TextField company = field("Nom de l'entreprise");
        TextField address = field("Adresse de l'entrepôt");
        form.getChildren().addAll(firstName, lastName, email, phone, company, address);
        dialog.getDialogPane().setContent(form);
        dialog.setResultConverter(button -> {
            if (button.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                showTemporaryPassword(source);
            }
            return null;
        });
        dialog.showAndWait();
    }

    private static void showTemporaryPassword(Button source) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(source.getScene().getWindow());
        dialog.setTitle("Mot de passe temporaire");
        dialog.setResizable(false);
        dialog.getDialogPane().setPrefWidth(480);
        dialog.getDialogPane().setMaxWidth(480);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Label message = new Label("Mot de passe temporaire : Djassa-2026");
        message.setWrapText(true);
        message.getStyleClass().add("page-title");
        dialog.getDialogPane().setContent(message);
        dialog.showAndWait();
    }

    private static VBox createRatesForm() {
        VBox card = createCard("Tarifs & commission");
        TextField commission = field("Commission (%)");
        TextField fixed = field("Frais fixes (FCFA)");
        TextField kg = field("Tarif au kg (FCFA)");
        TextField rate = field("Taux EUR / FCFA");
        Label preview = new Label("Aperçu : exemple de calcul");
        preview.setWrapText(true);
        Button save = createActionButton("Enregistrer les tarifs");
        save.setOnAction(event -> preview.setText("Aperçu : 10 % + "
                + fixed.getText() + " FCFA + " + kg.getText()
                + " FCFA/kg, taux " + rate.getText()));
        card.getChildren().addAll(
                commission, fixed, kg, rate, preview, save);
        return card;
    }

    private static VBox createProfileForm(String title) {
        VBox card = createCard(title);
        card.getChildren().addAll(
                field("Nom"), field("E-mail"), field("Téléphone"),
                field("Ancien mot de passe"), field("Nouveau mot de passe"),
                createActionButton("Enregistrer"));
        return card;
    }

    private static VBox createWeightCalculator() {
        VBox card = createCard("Calcul Poids & Transport");
        TextField weight = field("Poids réel (kg)");
        TextField rate = field("Tarif au kg (FCFA)");
        Label result = new Label("Coût estimé : 0 FCFA");
        result.getStyleClass().add("card-title");
        Button calculate = createActionButton("Calculer");
        calculate.setOnAction(event -> {
            try {
                result.setText("Coût estimé : "
                        + Math.round(Double.parseDouble(weight.getText())
                        * Double.parseDouble(rate.getText())) + " FCFA");
            } catch (NumberFormatException exception) {
                result.setText("Veuillez saisir des nombres valides.");
            }
        });
        card.getChildren().addAll(weight, rate, calculate, result);
        return card;
    }

    private static VBox createSupportForm() {
        VBox card = createCard("Support & administration");
        TextArea message = new TextArea();
        message.setPromptText("Décrivez votre demande...");
        message.setPrefRowCount(6);
        card.getChildren().addAll(field("Sujet"), message,
                createActionButton("Envoyer au support"));
        return card;
    }

    private static VBox createNewOrder() {
        VBox card = createCard("Nouvelle commande");
        TextField url = field("Lien de l'article");
        TextField name = field("Nom de l'article");
        TextField size = field("Taille");
        TextField color = field("Couleur");
        TextField quantity = field("Quantité");
        TextField price = field("Prix unitaire (EUR)");
        Label source = new Label("Source détectée : —");
        url.textProperty().addListener((observable, oldValue, value) -> {
            String lower = value == null ? "" : value.toLowerCase();
            source.setText("Source détectée : "
                    + (lower.contains("shein") ? "Shein"
                    : lower.contains("amazon") ? "Amazon"
                    : lower.contains("aliexpress") ? "AliExpress" : "—"));
        });
        card.getChildren().addAll(url, source, name, size, color, quantity, price,
                createActionButton("Ajouter l'article"),
                createTable(List.of("Article", "Source", "Quantité", "Prix"),
                        List.of(List.of("Robe été", "Shein", "1", "48 EUR"))));
        return card;
    }

    private static VBox createCart() {
        HBox layout = new HBox(16);
        VBox addCard = createCard("Ajouter un article");
        TextField link = field("Lien du produit");
        TextField name = field("Nom de l'article");
        HBox choices = new HBox(10);
        TextField color = field("Couleur");
        TextField size = field("Taille");
        choices.getChildren().addAll(color, size);
        HBox values = new HBox(10);
        TextField price = field("Prix unitaire (FCFA)");
        TextField quantity = field("Quantité");
        quantity.setText("1");
        values.getChildren().addAll(price, quantity);
        Label message = new Label();
        message.getStyleClass().add("error-message");
        message.setWrapText(true);
        Button add = createActionButton("+ Ajouter au panier");
        add.setOnAction(event -> {
            if (name.getText().isBlank()) {
                message.setText("Renseigne le nom de l'article.");
                message.getStyleClass().remove("success-message");
                message.getStyleClass().add("error-message");
                return;
            }
            int unitPrice;
            int quantityValue;
            try {
                unitPrice = Integer.parseInt(price.getText().trim());
                quantityValue = Integer.parseInt(quantity.getText().trim());
                if (unitPrice <= 0) throw new NumberFormatException();
                if (quantityValue < 1) throw new NumberFormatException();
            } catch (NumberFormatException exception) {
                message.setText(unitPriceValue(price.getText()) <= 0
                        ? "Indique un prix valide en FCFA (nombre entier positif)."
                        : "La quantite doit etre au moins 1.");
                message.getStyleClass().remove("success-message");
                message.getStyleClass().add("error-message");
                return;
            }
            message.setText(name.getText() + " ajouté au panier.");
            message.getStyleClass().remove("error-message");
            message.getStyleClass().add("success-message");
            link.clear();
            name.clear();
            color.clear();
            size.clear();
            price.clear();
            quantity.setText("1");
            link.requestFocus();
        });
        addCard.getChildren().addAll(link, name, choices, values, add, message);

        VBox articles = createCard("Articles du panier");
        Label count = new Label("2 articles");
        count.getStyleClass().add("role-badge");
        articles.getChildren().addAll(count, createTable(
                List.of("Article", "Détail", "Quantité", "Prix", "Total"),
                List.of(
                        List.of("Robe été", "Rose · M", "1", Fmt.fcfa(31000), Fmt.fcfa(31000)),
                        List.of("Casque", "Noir · Standard", "1", Fmt.fcfa(64000), Fmt.fcfa(64000)))));

        VBox summary = createCard("Récapitulatif");
        summary.setPrefWidth(300);
        summary.setMinWidth(300);
        summary.setMaxWidth(300);
        int articlesTotal = 95000;
        int frais = (int) (articlesTotal * 0.10) + 500;
        int total = articlesTotal + frais;
        summary.getChildren().addAll(
                recapRow("Total des articles", Fmt.fcfa(articlesTotal)),
                recapRow("Frais de service", Fmt.fcfa(frais)),
                recapRow("Total à payer", Fmt.fcfa(total)),
                createActionButton("Passer au paiement â†’"),
                note("Les frais de service couvrent la prise en charge de votre commande : 10 % du total des articles + 500 FCFA."));
        VBox left = new VBox(16, addCard, articles);
        HBox.setHgrow(left, Priority.ALWAYS);
        layout.getChildren().addAll(left, summary);
        return wrap(layout);
    }

    private static int unitPriceValue(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private static HBox recapRow(String label, String value) {
        HBox row = new HBox();
        Label left = new Label(label);
        left.getStyleClass().add("detail-cle");
        Label right = new Label(value);
        right.getStyleClass().add("detail-val");
        HBox.setHgrow(left, Priority.ALWAYS);
        row.getChildren().addAll(left, right);
        return row;
    }

    private static Label note(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("page-subtitle");
        label.setWrapText(true);
        return label;
    }

    private static VBox createPayment() {
        VBox card = createCard("Paiement");
        HBox modes = new HBox(10);
        final String[] selected = {null};
        Label confirmation = new Label();
        confirmation.getStyleClass().add("error-message");
        for (String mode : List.of("WAVE", "ORANGE_MONEY", "MTN_MOMO", "CARTE")) {
            Button button = new Button(Fmt.methode(mode));
            button.getStyleClass().add("payment-option");
            button.setOnAction(event -> {
                for (javafx.scene.Node node : modes.getChildren()) {
                    node.getStyleClass().remove("selected");
                }
                button.getStyleClass().add("selected");
                selected[0] = mode;
                confirmation.setText("");
            });
            modes.getChildren().add(button);
        }
        Button pay = createActionButton("Payer " + Fmt.fcfa(105100));
        pay.setOnAction(event -> confirmation.setText(
                selected[0] == null
                        ? "Choisis un moyen de paiement."
                        : "Paiement confirmé — Référence SIMU-" + System.currentTimeMillis()));
        card.getChildren().addAll(modes, pay, confirmation,
                new Label("Paiement simulé jusqu'au raccordement du backend."));
        return card;
    }

    private static VBox createTracking() {
        VBox card = createCard("Suivi de ma commande");
        HBox progress = new HBox(8);
        for (String step : List.of("Payée", "Achetée", "Reçue", "Expédiée",
                "Arrivée", "Livrée")) {
            Label label = new Label(step);
            label.getStyleClass().add("progress-step");
            progress.getChildren().add(label);
        }
        card.getChildren().addAll(
                new Label("Commande DF-1048"),
                progress,
                recapRow("Statut actuel", "Reçue à l'entrepôt"),
                createTable(List.of("Date", "Événement"),
                        List.of(List.of("15/12", "Colis reçu à l'entrepôt"),
                                List.of("12/12", "Commande payée"))));
        return card;
    }

    private static VBox createNotifications() {
        VBox card = createCard("Notifications");
        card.getChildren().addAll(
                new Label("• Votre commande DF-1048 est arrivée à l'entrepôt"),
                new Label("• Paiement confirmé"),
                createActionButton("Tout marquer comme lu"));
        return card;
    }

    private static VBox createTableCard(String title, List<String> headers,
                                        List<List<String>> rows) {
        VBox card = createCard(title);
        card.getChildren().add(createTable(headers, rows));
        return card;
    }

    private static VBox createPayments() {
        VBox card = createTableCard("Paiements Mobile Money",
                List.of("Référence", "Client", "Mode", "Montant", "Statut", "Date"),
                List.of(
                        List.of("PAY-2451", "Awa Koné", "Wave",
                                "54 000 FCFA", "Réussi", "15/12/2026"),
                        List.of("PAY-2450", "Moussa Traoré", "MTN",
                                "78 000 FCFA", "En attente", "15/12/2026")));
        card.getChildren().add(new Label("Total du jour : 132 000 FCFA"));
        return card;
    }

    private static VBox createCard(String title) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        Label label = new Label(title);
        label.getStyleClass().add("card-title");
        card.getChildren().add(label);
        return card;
    }

    private static VBox wrap(Node node) {
        VBox box = new VBox(node);
        box.setPadding(new Insets(0));
        return box;
    }

    private static TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    private static Button createActionButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        return button;
    }

    private static TableView<List<String>> createTable(List<String> columns,
                                                        List<List<String>> rows) {
        TableView<List<String>> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(48);
        table.setPrefHeight(288);
        table.setMinHeight(288);
        table.setMaxHeight(288);
        table.getStyleClass().add("data-table");
        for (int i = 0; i < columns.size(); i++) {
            final int index = i;
            TableColumn<List<String>, String> column =
                    new TableColumn<>(columns.get(i));
            column.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().get(index)));
            column.setCellFactory(value -> createEllipsisCell());
            column.setSortable(false);
            table.getColumns().add(column);
        }
        table.setItems(FXCollections.observableArrayList(rows));
        return table;
    }

    private static TableView<List<String>> createTable() {
        TableView<List<String>> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(48);
        table.setPrefHeight(288);
        table.setMinHeight(288);
        table.setMaxHeight(288);
        table.getStyleClass().add("data-table");

        String[] columns = {"N°", "Source / Article", "Client",
                "Montant", "Statut", "Actions"};
        for (int i = 0; i < columns.length; i++) {
            final int index = i;
            TableColumn<List<String>, String> column =
                    new TableColumn<>(columns[i]);
            column.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().get(index)));
            column.setCellFactory(value -> createEllipsisCell());
            column.setSortable(false);
            table.getColumns().add(column);
        }
        table.setItems(FXCollections.observableArrayList(
                List.of("DF-1048", "Shein — Robe été", "Awa Koné",
                        "54 000 FCFA", "En attente", "Détails"),
                List.of("DF-1047", "Amazon — Casque", "Moussa Traoré",
                        "78 000 FCFA", "Payée", "Détails"),
                List.of("DF-1046", "AliExpress — Chaussures", "Kadia Diallo",
                        "42 500 FCFA", "Expédiée", "Suivre")));
        return table;
    }

    private static TableCell<List<String>, String> createEllipsisCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTextOverrun(OverrunStyle.ELLIPSIS);
                    setTooltip(new Tooltip(item));
                }
            }
        };
    }

    private static String titleFor(Route route) {
        String text = route.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
