package com.djassafly.ui.data;

import com.djassafly.ui.data.mock.MockAdminFacade;
import com.djassafly.ui.data.mock.MockNotificationFacade;
import com.djassafly.ui.data.mock.MockTransitaireFacade;
import com.djassafly.ui.data.backend.BackendAuthFacade;
import com.djassafly.ui.data.backend.BackendCommandeFacade;
import com.djassafly.ui.data.mock.MockAuthFacade;

public final class Facades {
    private static final AuthFacade AUTH = Boolean.parseBoolean(
            System.getProperty("djassafly.mock", "false"))
            ? new MockAuthFacade() : new BackendAuthFacade();
    private static final CommandeFacade COMMANDES = new BackendCommandeFacade();
    private static final AdminFacade ADMIN = new MockAdminFacade();
    private static final TransitaireFacade TRANSITAIRE = new MockTransitaireFacade();
    private static final NotificationFacade NOTIFICATIONS =
            new MockNotificationFacade();
    private static final CartFacade CART = new com.djassafly.ui.data.mock.MockCartFacade();

    private Facades() {
    }

    public static AuthFacade auth() {
        return AUTH;
    }

    public static CommandeFacade commandes() {
        return COMMANDES;
    }

    public static AdminFacade admin() {
        return ADMIN;
    }

    public static TransitaireFacade transitaire() {
        return TRANSITAIRE;
    }

    public static NotificationFacade notifications() {
        return NOTIFICATIONS;
    }

    public static CartFacade cart() {
        return CART;
    }
}
