package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.AdminFacade;
import com.djassafly.ui.data.dto.ClientRow;
import com.djassafly.ui.data.dto.CommandeRow;
import com.djassafly.ui.data.dto.PaymentRow;
import com.djassafly.ui.data.dto.TransitaireRow;

import java.util.ArrayList;
import java.util.List;

public final class MockAdminFacade implements AdminFacade {
    private final List<TransitaireRow> transitaires = new ArrayList<>(List.of(
            new TransitaireRow("Paris Cargo", "Jean Dupont", "jean@pariscargo.fr",
                    "+33 1 23", "Hub Paris - CDG", 42, true)));

    @Override
    public List<CommandeRow> commandes() {
        return List.of(
                new CommandeRow("DF-1048", "Awa Koné", "Shein", "Robe été",
                        "48 EUR", "54 000 FCFA", "Paris Cargo", "EN_ATTENTE"),
                new CommandeRow("DF-1047", "Moussa Traoré", "Amazon", "Casque",
                        "64 EUR", "78 000 FCFA", "Africa Transit", "PAYEE"));
    }

    @Override
    public List<PaymentRow> paiements() {
        return List.of(
                new PaymentRow("PAY-2451", "Awa Koné", "Wave",
                        "54 000 FCFA", "Réussi", "15/12/2026"));
    }

    @Override
    public List<TransitaireRow> transitaires() {
        return List.copyOf(transitaires);
    }

    @Override
    public List<ClientRow> clients() {
        return List.of(
                new ClientRow("Awa Koné", "awa@example.com", "+225 01", 8,
                        "10/11/2026"));
    }

    @Override
    public void ajouterTransitaire(TransitaireRow transitaire) {
        transitaires.add(transitaire);
    }
}
