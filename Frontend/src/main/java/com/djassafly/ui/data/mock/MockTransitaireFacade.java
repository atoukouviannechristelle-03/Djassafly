package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.TransitaireFacade;
import com.djassafly.ui.data.dto.CommandeRow;

import java.util.List;

public final class MockTransitaireFacade implements TransitaireFacade {
    @Override
    public List<CommandeRow> colis() {
        return List.of(
                new CommandeRow("DF-1048", "Awa Koné", "Shein", "Robe été",
                        "48 EUR", "54 000 FCFA", "Paris Cargo", "ACHETEE"),
                new CommandeRow("DF-1047", "Moussa Traoré", "Amazon", "Casque",
                        "64 EUR", "78 000 FCFA", "Africa Transit", "RECUE_ENTREPOT"));
    }

    @Override
    public void mettreAJour(String numeroCommande, String statut) {
        // La mise à jour réelle sera fournie par l'adaptateur backend.
    }
}
