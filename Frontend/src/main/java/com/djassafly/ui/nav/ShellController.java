package com.djassafly.ui.nav;

import com.djassafly.ui.data.Role;
import com.djassafly.ui.data.Session;

public final class ShellController {
    private final SceneManager sceneManager;

    public ShellController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    public boolean canOpen(Route route) {
        Role role = roleFor(route);
        return role == Session.get().getRole();
    }

    public void open(Route route) {
        if (canOpen(route)) {
            sceneManager.show(route);
        } else {
            sceneManager.show(Route.LOGIN);
        }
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
}
