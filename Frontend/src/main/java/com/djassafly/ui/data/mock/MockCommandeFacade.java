package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.CommandeFacade;
import com.djassafly.ui.data.dto.CommandeRow;
import com.djassafly.ui.data.dto.StatCardData;

import java.util.ArrayList;
import java.util.List;

public final class MockCommandeFacade implements CommandeFacade {
    private final List<CommandeRow> commandes = new ArrayList<>(List.of(
            new CommandeRow("DF-1048", "Awa Koné", "Shein", "Robe été",
                    "48 EUR", "54 000 FCFA", "Paris Cargo", "EN_ATTENTE"),
            new CommandeRow("DF-1047", "Moussa Traoré", "Amazon", "Casque",
                    "64 EUR", "78 000 FCFA", "Africa Transit", "PAYEE")));

    @Override
    public List<CommandeRow> commandes() {
        return List.copyOf(commandes);
    }

    @Override
    public List<StatCardData> statistiques() {
        return List.of(
                new StatCardData("Commandes", "6", "2 en cours"),
                new StatCardData("Articles", "14", "3 dans le panier"),
                new StatCardData("Paiements", "3", "Tout est à jour"),
                new StatCardData("Notifications", "5", "2 non lues"));
    }

    @Override
    public void ajouterArticle(String url, String nom, String taille,
                               String couleur, int quantite, String prixEur) {
        commandes.add(new CommandeRow("DF-" + (1050 + commandes.size()),
                "Client", url, nom, prixEur, "À calculer",
                "À affecter", "EN_ATTENTE"));
    }
}
