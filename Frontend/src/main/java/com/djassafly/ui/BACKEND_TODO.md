# Contrats attendus du backend

Le filtrage côté UI ne suffit pas : le back-end doit refuser de renvoyer les données des autres rôles.

- `CommandeService.listerPourClient(clientId)` : uniquement les commandes de ce client.
- `CommandeService.listerPourTransitaire(transitaireId)` : uniquement les commandes assignées à ce transitaire.
- `CommandeService.listerToutes()` : réservé au rôle ADMIN ; exception autrement.
- `CommandeService.assignerTransitaire(commandeId, transitaireId)` : réservé à ADMIN, avec notification au transitaire.
- Une notification administrateur doit être créée quand une commande passe à PAYEE.
- Une notification doit être créée pour le client à chaque changement de statut.
- `transitaire_id` reste nul tant qu'aucune mise en relation ADMIN n'a été effectuée.
- Statuts attendus : PANIER, PAYEE, ACHETEE, RECUE_ENTREPOT, EXPEDIEE, ARRIVEE.
- Frais de service : arrondi(total articles * 10 / 100) + 500 FCFA.
- Moyens : WAVE, ORANGE_MONEY, MTN_MOMO, CARTE.

L'interface utilisateur utilise exclusivement les facades de `ui/data`.

- `AuthFacade.login(email, password)` : retourne rôle, nom affiché et `doitChangerMotDePasse`.
- `CommandeFacade.commandes()` : liste des commandes du client.
- `CommandeFacade.statistiques()` : cartes statistiques du client.
- `CommandeFacade.ajouterArticle(...)` : ajoute un article au panier.
- `AdminFacade.commandes()` : liste complète des commandes et devis.
- `AdminFacade.paiements()` : liste des paiements Mobile Money.
- `AdminFacade.transitaires()` : liste des transitaires.
- `AdminFacade.clients()` : liste des clients.
- `AdminFacade.ajouterTransitaire(...)` : crée le compte et retourne le mot de passe temporaire.
- `TransitaireFacade.colis()` : liste des colis affectés.
- `TransitaireFacade.mettreAJour(numeroCommande, statut)` : met à jour l'étape et notifie le client.
- `NotificationFacade.notifications()` : notifications du client.
- `NotificationFacade.toutMarquerCommeLu()` : marque toutes les notifications comme lues.

Les implémentations factices sont dans `ui/data/mock`. Aucun appel SQL ou service backend n'est placé dans les contrôleurs.
