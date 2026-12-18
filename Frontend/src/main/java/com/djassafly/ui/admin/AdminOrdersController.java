package com.djassafly.ui.admin;

import app.model.Commande;
import app.model.StatutCommande;
import app.service.CommandeService;
import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.ScreenController;

public final class AdminOrdersController extends ScreenController {
    private final CommandeService commandeService = new CommandeService();

    @Override protected Route route() { return Route.ADMIN_ORDERS; }

    /** Fait avancer une commande vers son prochain statut. */
    public void avancerCommande(Commande commande) {
        commandeService.avancer(commande);
    }

    /** Définit un nouveau statut en appliquant les règles métier du Backend. */
    public void changerStatut(Commande commande, StatutCommande statut) {
        commandeService.changerStatut(commande, statut);
    }
}
