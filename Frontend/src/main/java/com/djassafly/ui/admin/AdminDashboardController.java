package com.djassafly.ui.admin;

import com.djassafly.ui.components.StatusBadge;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.nav.ScreenController;
import com.djassafly.ui.util.Fmt;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public final class AdminDashboardController extends ScreenController {
    private final SceneManager sceneManager;
    private final List<Order> orders = new ArrayList<>(List.of(
            new Order(3, "Kone Awa", "0707070707", "Cocody, Abidjan, Côte d'Ivoire", "16/12/2026", "PAYEE",
                    List.of(new Article("Robe", "noire · M", 1, 125000), new Article("Sac", "beige · U", 1, 177500)), "WAVE", "SIMU-1797428195580"),
            new Order(5, "N'Guessan Paul", "0555550505", "Marcory, Abidjan, Côte d'Ivoire", "16/12/2026", "RECUE_ENTREPOT",
                    List.of(new Article("Casque audio", "noir · U", 1, 90000)), "ORANGE_MONEY", "SIMU-1797428197000"),
            new Order(4, "Traoré Ibrahim", "0505050505", "Yopougon, Abidjan, Côte d'Ivoire", "16/12/2026", "ACHETEE",
                    List.of(new Article("Montre", "argent · L", 1, 45000)), "MTN_MOMO", "SIMU-1797428196600"),
            new Order(6, "Kouassi Jean", "0777777777", "Treichville, Abidjan, Côte d'Ivoire", "16/12/2026", "PANIER",
                    List.of(new Article("T-shirt", "blanc · XL", 2, 15000)), null, null),
            new Order(2, "Diallo Mariam", "0101010101", "Bouaké, Gbêkê, Côte d'Ivoire", "14/12/2026", "ARRIVEE",
                    List.of(new Article("Chaussures", "blanches · 42", 1, 60000)), "CARTE", "SIMU-1797428196000")));
    private static final String[] STATUSES =
            {"PANIER", "PAYEE", "ACHETEE", "RECUE_ENTREPOT", "EXPEDIEE", "ARRIVEE"};
    private String filter = "TOUTES";
    private int selectedId = 3;
    private String actionMessage = "";

    public AdminDashboardController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @Override
    protected Route route() {
        return Route.ADMIN_DASHBOARD;
    }

    @FXML
    @Override
    protected void initialize() {
        root.getChildren().clear();
        render();
    }

    private void render() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(24));
        page.getStyleClass().add("admin-page");
        HBox header = new HBox();
        VBox titles = new VBox(4);
        Label title = new Label("Commandes");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Consultez les commandes des clients et faites avancer leur statut.");
        subtitle.getStyleClass().add("page-subtitle");
        titles.getChildren().addAll(title, subtitle);
        HBox.setHgrow(titles, Priority.ALWAYS);
        Label count = new Label(orders.size() + (orders.size() > 1 ? " COMMANDES" : " COMMANDE"));
        count.getStyleClass().add("admin-count");
        header.getChildren().addAll(titles, count);
        page.getChildren().add(header);

        HBox grid = new HBox(18);
        VBox list = listCard();
        VBox detail = detailCard();
        HBox.setHgrow(list, Priority.ALWAYS);
        detail.setPrefWidth(430);
        detail.setMaxWidth(430);
        grid.getChildren().addAll(list, detail);
        page.getChildren().add(grid);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        root.getChildren().setAll(scroll);
    }

    private VBox listCard() {
        VBox card = card("Toutes les commandes");
        HBox filters = new HBox(8);
        filters.getStyleClass().add("admin-filters");
        filters.getChildren().add(filterButton("Toutes", "TOUTES"));
        for (String status : STATUSES) filters.getChildren().add(filterButton(statusLabel(status), status));
        card.getChildren().add(filters);

        VBox rows = new VBox(8);
        for (Order order : orders) {
            if (!filter.equals("TOUTES") && !order.status.equals(filter)) continue;
            Button row = new Button();
            row.getStyleClass().addAll("admin-order-row");
            if (order.id == selectedId) row.getStyleClass().add("selected");
            row.setMaxWidth(Double.MAX_VALUE);
            HBox content = new HBox();
            VBox left = new VBox(3,
                    label("Commande #" + order.id, "admin-order-number"),
                    label(order.client + " · " + order.date, "admin-order-client"));
            HBox.setHgrow(left, Priority.ALWAYS);
            VBox right = new VBox(4);
            right.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            right.getChildren().addAll(label(Fmt.fcfa(total(order)), "admin-order-total"), new StatusBadge(order.status));
            content.getChildren().addAll(left, right);
            row.setGraphic(content);
            row.setOnAction(event -> {
                selectedId = order.id;
                actionMessage = "";
                render();
            });
            rows.getChildren().add(row);
        }
        if (rows.getChildren().isEmpty()) rows.getChildren().add(new Label("Aucune commande avec ce statut."));
        card.getChildren().add(rows);
        return card;
    }

    private Button filterButton(String text, String code) {
        long count = code.equals("TOUTES") ? orders.size()
                : orders.stream().filter(o -> o.status.equals(code)).count();
        Button button = new Button(text + " (" + count + ")");
        button.getStyleClass().addAll("admin-filter");
        if (filter.equals(code)) button.getStyleClass().add("active");
        button.setOnAction(event -> {
            filter = code;
            actionMessage = "";
            render();
        });
        return button;
    }

    private VBox detailCard() {
        Order order = orders.stream().filter(o -> o.id == selectedId).findFirst().orElse(orders.get(0));
        VBox card = card("Commande #" + order.id);
        card.getChildren().add(new StatusBadge(order.status));
        card.getChildren().addAll(
                section("CLIENT"),
                detail("Nom", order.client),
                detail("Téléphone", order.phone),
                detail("Adresse", order.address),
                detail("Date", order.date),
                section("ARTICLES"));
        for (Article article : order.articles) {
            HBox row = new HBox();
            VBox left = new VBox(2,
                    label(article.name, "admin-article-name"),
                    label(article.details, "admin-article-detail"));
            HBox.setHgrow(left, Priority.ALWAYS);
            row.getChildren().addAll(left, label(Integer.toString(article.quantity), ""), label(Fmt.fcfa(article.unitPrice * article.quantity), ""));
            card.getChildren().add(row);
        }
        int articles = order.articles.stream().mapToInt(a -> a.unitPrice * a.quantity).sum();
        int fees = (int) Math.round(articles * 10.0 / 100.0) + 500;
        card.getChildren().addAll(recap("Total des articles", Fmt.fcfa(articles)),
                recap("Frais de service (10 % + 500 FCFA)", Fmt.fcfa(fees)),
                recap("Total", Fmt.fcfa(articles + fees)),
                section("PAIEMENT"));
        if (order.paymentMethod == null) card.getChildren().add(detail("Paiement", "Aucun paiement (panier)"));
        else card.getChildren().addAll(detail("Moyen", method(order.paymentMethod)), detail("Référence", order.paymentReference), detail("Statut", "REUSSI"));

        HBox actions = new HBox(10);
        Button advance = new Button(index(order.status) >= STATUSES.length - 1 ? "Commande arrivée" : "Avancer d'une étape →");
        advance.getStyleClass().add("djf-primary");
        advance.setDisable(index(order.status) >= STATUSES.length - 1);
        advance.setOnAction(event -> advance(order));
        ComboBox<String> jump = new ComboBox<>();
        jump.setPromptText("Aller à un statut…");
        for (String status : STATUSES) {
            if (!status.equals(order.status)) jump.getItems().add(statusLabel(status) + (index(status) < index(order.status) ? " (retour interdit)" : ""));
        }
        jump.setOnAction(event -> jump(order, jump.getValue()));
        actions.getChildren().addAll(advance, jump);
        card.getChildren().addAll(actions,
                label(actionMessage.isEmpty() ? "Le changement de statut est enregistré dans l'historique.\nRetour en arrière interdit · « La commande est deja arrivee. » à la fin." : actionMessage, "admin-note"));
        return card;
    }

    private void advance(Order order) {
        int i = index(order.status);
        if (i >= STATUSES.length - 1) actionMessage = "La commande est deja arrivee.";
        else {
            String old = order.status;
            order.status = STATUSES[i + 1];
            actionMessage = "Statut passé à " + order.status + " (historique : " + old + " → " + order.status + ").";
        }
        render();
    }

    private void jump(Order order, String value) {
        if (value == null) return;
        String code = statusCode(value.replace(" (retour interdit)", ""));
        if (index(code) <= index(order.status)) actionMessage = "Retour en arriere interdit.";
        else {
            String old = order.status;
            order.status = code;
            actionMessage = "Statut changé en " + code + " (saut en avant : " + old + " → " + code + ").";
        }
        render();
    }

    private VBox card(String title) {
        VBox card = new VBox(10);
        card.getStyleClass().add("djf-card");
        card.getChildren().add(label(title, "djf-card-title"));
        return card;
    }

    private Label section(String text) { return label(text, "admin-section"); }
    private HBox detail(String key, String value) {
        HBox row = new HBox();
        row.getChildren().addAll(label(key, "admin-detail-key"), label(value, "admin-detail-value"));
        return row;
    }
    private HBox recap(String key, String value) { return detail(key, value); }
    private Label label(String text, String style) { Label l = new Label(text); l.getStyleClass().add(style); return l; }
    private int total(Order o) { return o.articles.stream().mapToInt(a -> a.unitPrice * a.quantity).sum(); }
    private int index(String s) { for (int i = 0; i < STATUSES.length; i++) if (STATUSES[i].equals(s)) return i; return 0; }
    private String statusLabel(String s) { return switch (s) { case "PANIER" -> "Panier"; case "PAYEE" -> "Payée"; case "ACHETEE" -> "Achetée"; case "RECUE_ENTREPOT" -> "Reçue à l'entrepôt"; case "EXPEDIEE" -> "Expédiée"; default -> "Arrivée"; }; }
    private String statusCode(String label) { for (String s : STATUSES) if (statusLabel(s).equals(label)) return s; return label; }
    private String method(String code) { return switch (code) { case "WAVE" -> "Wave"; case "ORANGE_MONEY" -> "Orange Money"; case "MTN_MOMO" -> "MTN MoMo"; default -> "Carte bancaire"; }; }

    private record Article(String name, String details, int quantity, int unitPrice) {}
    private static final class Order {
        final int id; final String client, phone, address, date; String status;
        final List<Article> articles; final String paymentMethod, paymentReference;
        Order(int id, String client, String phone, String address, String date, String status,
              List<Article> articles, String paymentMethod, String paymentReference) {
            this.id = id; this.client = client; this.phone = phone; this.address = address;
            this.date = date; this.status = status; this.articles = articles;
            this.paymentMethod = paymentMethod; this.paymentReference = paymentReference;
        }
    }
}
