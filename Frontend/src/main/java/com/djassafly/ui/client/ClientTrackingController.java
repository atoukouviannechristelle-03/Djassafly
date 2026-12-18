package com.djassafly.ui.client;

import com.djassafly.ui.components.StatusBadge;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.nav.ScreenController;
import com.djassafly.ui.util.Fmt;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class ClientTrackingController extends ScreenController {
    private final SceneManager sceneManager;
    private String demoStatus = "PAYEE";
    private static final String[] STATUSES =
            {"PANIER", "PAYEE", "ACHETEE", "RECUE_ENTREPOT", "EXPEDIEE", "ARRIVEE"};

    public ClientTrackingController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @Override
    protected Route route() {
        return Route.CLIENT_TRACKING;
    }

    @FXML
    @Override
    protected void initialize() {
        root.getChildren().clear();
        VBox page = new VBox(18);
        page.setPadding(new Insets(24));
        page.getStyleClass().add("tracking-page");
        HBox header = new HBox();
        VBox titles = new VBox(4);
        Label title = new Label("Mes commandes");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Suivez l'avancement de vos colis, du panier jusqu'à l'arrivée.");
        subtitle.getStyleClass().add("page-subtitle");
        titles.getChildren().addAll(title, subtitle);
        HBox.setHgrow(titles, Priority.ALWAYS);
        Button newOrder = new Button("+ Nouvelle commande");
        newOrder.getStyleClass().add("djf-secondary");
        newOrder.setOnAction(event -> sceneManager.show(Route.CLIENT_CART));
        header.getChildren().addAll(titles, newOrder);
        page.getChildren().add(header);

        page.getChildren().addAll(orderCard3(), orderCard4());
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        root.getChildren().add(scroll);
    }

    private VBox orderCard3() {
        VBox card = new VBox(12);
        card.getStyleClass().add("tracking-card");
        HBox head = orderHeader("3", "16/12/2026", "2 articles", demoStatus);
        card.getChildren().addAll(
                head,
                articleRow("Robe", "(noire · M) × 1", 125000),
                articleRow("Sac", "(beige · U) × 1", 177500),
                stepper(demoStatus),
                paymentFooter("Payée via ", "Wave", " · Réf. SIMU-1797428195580", 333250));
        if (Boolean.parseBoolean(System.getProperty("djassafly.demo", "false"))) {
            HBox demo = new HBox(10);
            demo.setAlignment(Pos.CENTER_LEFT);
            demo.getStyleClass().add("demo-zone");
            Label label = new Label("Mode démo (simule l'admin) :");
            label.getStyleClass().add("djf-note");
            Button next = new Button("Étape suivante →");
            next.getStyleClass().add("djf-demo");
            next.setOnAction(event -> advance(card));
            Button reset = new Button("Réinitialiser");
            reset.getStyleClass().add("djf-link-button");
            reset.setOnAction(event -> {
                demoStatus = "PAYEE";
                rebuild();
            });
            demo.getChildren().addAll(label, next, reset);
            card.getChildren().add(demo);
        }
        return card;
    }

    private VBox orderCard4() {
        VBox card = new VBox(12);
        card.getStyleClass().add("tracking-card");
        card.getChildren().addAll(
                orderHeader("4", "15/12/2026", "1 article", "PANIER"),
                articleRow("Montre", "(argent · L) × 1", 45000),
                stepper("PANIER"),
                paymentFooter("Paiement en attente → ", "", " payer cette commande", 50000));
        return card;
    }

    private HBox orderHeader(String id, String date, String count, String status) {
        HBox head = new HBox();
        VBox left = new VBox(3);
        Label number = new Label("Commande #" + id);
        number.getStyleClass().add("tracking-order-number");
        Label meta = new Label("Passée le " + date + " · " + count);
        meta.getStyleClass().add("tracking-order-meta");
        left.getChildren().addAll(number, meta);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        head.getChildren().addAll(left, spacer, new StatusBadge(status));
        return head;
    }

    private HBox articleRow(String name, String details, int amount) {
        HBox row = new HBox();
        Label left = new Label(name + " " + details);
        HBox.setHgrow(left, Priority.ALWAYS);
        Label right = new Label(Fmt.fcfa(amount));
        right.getStyleClass().add("tracking-amount");
        row.getChildren().addAll(left, right);
        return row;
    }

    private HBox stepper(String status) {
        HBox stepper = new HBox();
        stepper.getStyleClass().add("tracking-stepper");
        int current = index(status);
        for (int i = 0; i < STATUSES.length; i++) {
            VBox step = new VBox(5);
            step.setAlignment(Pos.TOP_CENTER);
            HBox.setHgrow(step, Priority.ALWAYS);
            Label circle = new Label(i < current ? "✓" : Integer.toString(i + 1));
            circle.getStyleClass().addAll("tracking-circle",
                    i < current ? "done" : i == current ? "current" : "future");
            Label label = new Label(STATUSES[i].replace("_", " "));
            label.getStyleClass().add("tracking-step-label");
            step.getChildren().addAll(circle, label);
            stepper.getChildren().add(step);
        }
        return stepper;
    }

    private HBox paymentFooter(String prefix, String method, String suffix, int total) {
        HBox footer = new HBox();
        footer.getStyleClass().add("tracking-footer");
        Label left = new Label(prefix + method + suffix);
        HBox.setHgrow(left, Priority.ALWAYS);
        Label right = new Label("Total : " + Fmt.fcfa(total));
        right.getStyleClass().add("tracking-total");
        footer.getChildren().addAll(left, right);
        return footer;
    }

    private int index(String status) {
        for (int i = 0; i < STATUSES.length; i++) {
            if (STATUSES[i].equals(status)) return i;
        }
        return 0;
    }

    private void advance(VBox card) {
        int i = index(demoStatus);
        if (i < STATUSES.length - 1) demoStatus = STATUSES[i + 1];
        rebuild();
    }

    private void rebuild() {
        initialize();
    }
}
