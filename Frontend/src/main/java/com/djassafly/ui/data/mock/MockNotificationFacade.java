package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.NotificationFacade;
import com.djassafly.ui.data.dto.NotificationRow;

import java.util.List;

public final class MockNotificationFacade implements NotificationFacade {
    @Override
    public List<NotificationRow> notifications() {
        return List.of(
                new NotificationRow("Votre commande est arrivée", "15/12", true),
                new NotificationRow("Paiement confirmé", "12/12", false));
    }

    @Override
    public void toutMarquerCommeLu() {
        // La persistance réelle sera fournie par l'adaptateur backend.
    }
}
