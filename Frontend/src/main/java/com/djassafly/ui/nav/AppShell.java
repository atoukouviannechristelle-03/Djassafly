package com.djassafly.ui.nav;

import com.djassafly.ui.components.Sidebar;
import com.djassafly.ui.components.TopBar;
import com.djassafly.ui.data.Role;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;

public final class AppShell {
    private final BorderPane root = new BorderPane();

    public AppShell(SceneManager sceneManager, Route route, Role role) {
        root.setLeft(new Sidebar(sceneManager, role, route));
        root.setTop(new TopBar(titleFor(route)));
        ScrollPane scrollPane = new ScrollPane(sceneManager.loadScreen(route));
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("page-scroll");
        root.setCenter(scrollPane);
    }

    public Parent getRoot() {
        return root;
    }

    private String titleFor(Route route) {
        String text = route.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
