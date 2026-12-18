package com.djassafly.ui.nav;

import com.djassafly.ui.auth.ChangePasswordController;
import com.djassafly.ui.auth.LoginController;
import com.djassafly.ui.auth.RegisterController;
import com.djassafly.ui.client.ClientCartController;
import com.djassafly.ui.client.ClientPaymentController;
import com.djassafly.ui.client.ClientTrackingController;
import com.djassafly.ui.admin.AdminDashboardController;
import com.djassafly.ui.data.Facades;
import com.djassafly.ui.data.Role;
import com.djassafly.ui.data.Session;
import com.djassafly.ui.theme.DebugLayout;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class SceneManager {
    private final Stage stage;
    private final Scene scene;

    public SceneManager(Stage stage, Scene scene) {
        this.stage = stage;
        this.scene = scene;
        DebugLayout.install(scene);
    }

    public void show(Route route) {
        try {
            switch (route) {
                case LOGIN -> scene.setRoot(loadFxml("/fxml/login.fxml",
                        new LoginController(this)));
                case REGISTER -> scene.setRoot(loadFxml("/fxml/register.fxml",
                        new RegisterController(this)));
                case CHANGE_PASSWORD -> scene.setRoot(loadFxml(
                        "/fxml/change-password.fxml",
                        new ChangePasswordController(this)));
                default -> scene.setRoot(createShell(route));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de charger la vue " + route,
                    exception);
        }
    }

    public void login(String telephone, String password) {
        var result = Facades.auth().login(telephone, password);
        if (!result.success()) {
            throw new IllegalArgumentException(result.message());
        }
        Route destination = result.mustChangePassword()
                ? Route.CHANGE_PASSWORD : defaultRoute(result.role());
        System.out.println("Connexion OK : role=" + result.role()
                + " | ecran=" + destination);
        Session.get().setRole(result.role());
        Session.get().setDisplayName(result.displayName());
        show(destination);
    }

    public void logout() {
        Session.get().clear();
        show(Route.LOGIN);
    }

    public Route defaultRoute(Role role) {
        return switch (role) {
            case ADMIN -> Route.ADMIN_DASHBOARD;
            case TRANSITAIRE -> Route.TRANSITAIRE_DASHBOARD;
            case CLIENT -> Route.CLIENT_HOME;
        };
    }

    private Parent loadFxml(String resource, Object controller) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                getClass().getResource(resource)));
        loader.setCharset(StandardCharsets.UTF_8);
        loader.setController(controller);
        return loader.load();
    }

    public Parent loadScreen(Route route) {
        try {
            String file = route.name().toLowerCase().replace('_', '-') + ".fxml";
            if (route == Route.CLIENT_CART) {
                return loadFxml("/fxml/" + file, new ClientCartController(this));
            }
            if (route == Route.CLIENT_PAYMENT) {
                return loadFxml("/fxml/" + file, new ClientPaymentController(this));
            }
            if (route == Route.CLIENT_TRACKING) {
                return loadFxml("/fxml/" + file, new ClientTrackingController(this));
            }
            if (route == Route.ADMIN_DASHBOARD) {
                return loadFxml("/fxml/" + file, new AdminDashboardController(this));
            }
            return loadFxml("/fxml/" + file, null);
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de charger l'écran " + route,
                    exception);
        }
    }

    private Parent createShell(Route route) {
        if (!AccessGuard.canAccess(route, Session.get().getRole())) {
            Label label = new Label("Accès non autorisé");
            label.getStyleClass().add("page-title");
            return new StackPane(label);
        }
        Role requiredRole = roleFor(route);
        if (Session.get().getRole() != requiredRole) {
            Label label = new Label("Accès refusé. Veuillez vous reconnecter.");
            label.getStyleClass().add("page-title");
            return new StackPane(label);
        }
        return new AppShell(this, route, requiredRole).getRoot();
    }

    private Role roleFor(Route route) {
        if (route.name().startsWith("ADMIN_")) {
            return Role.ADMIN;
        }
        if (route.name().startsWith("TRANSITAIRE_")) {
            return Role.TRANSITAIRE;
        }
        return Role.CLIENT;
    }

    public Stage getStage() {
        return stage;
    }
}
