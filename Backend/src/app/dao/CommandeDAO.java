package app.dao;

import app.model.Commande;
import app.model.StatutCommande;
import app.service.PanierService;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CommandeDAO {

    //Creation d'une commande
    public void creer(Commande c) throws SQLException {
        int montantArticles = c.calculerTotal();
        int fraisService = new PanierService().calculerFrais(montantArticles);
        int montantTotal = montantArticles + fraisService;

        String sql = "INSERT INTO commande (id_client, montant_articles, frais_service, montant_total, statut_commande) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_commande";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, c.getIdClient());
            ps.setInt(2, montantArticles);
            ps.setInt(3, fraisService);
            ps.setInt(4, montantTotal);
            ps.setString(5, c.getStatut().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setId(rs.getInt("id_commande"));
                }
            }
        }
    }

    //Mise a jour du statut de la commande
    public void mettreAJourStatut(Commande c) throws SQLException {
        String sql = "UPDATE commande SET statut_commande = ? WHERE id_commande = ?";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getStatut().name());
            ps.setInt(2, c.getId());

            ps.executeUpdate();
        }
    }

    // ==================== AJOUTS : LECTURES POUR LE SUIVI ET L'ADMIN ====================

    // Colonnes lues pour chaque commande (avec les infos du client)
    // TO_CHAR transforme la date de la base en texte "jj/mm/aaaa" directement
    private static final String COLONNES =
            "c.id_commande, c.id_client, TO_CHAR(c.date_commande, 'DD/MM/YYYY') AS date_commande, "
          + "c.montant_total, c.statut_commande, "
          + "u.nom, u.prenom, u.telephone, cl.adresse, cl.ville, cl.pays ";

    // Relie commande -> client -> utilisateur pour avoir le nom, telephone, adresse
    private static final String TABLES =
            "FROM commande c "
          + "JOIN client cl ON cl.id_client = c.id_client "
          + "JOIN utilisateur u ON u.id_utilisateur = cl.id_utilisateur ";

    // Transforme une ligne SQL en objet Commande (utilise par les 3 lectures ci-dessous)
    private Commande lire(ResultSet rs) throws SQLException {
        Commande c = new Commande(rs.getInt("id_commande"), rs.getInt("id_client"));
        c.setStatut(StatutCommande.valueOf(rs.getString("statut_commande")));
        c.setDateCommande(rs.getString("date_commande"));
        c.setMontantTotal(rs.getInt("montant_total"));
        c.setNomClient(rs.getString("nom") + " " + rs.getString("prenom"));
        c.setTelephoneClient(rs.getString("telephone"));
        c.setAdresseClient(rs.getString("adresse") + ", "
                + rs.getString("ville") + ", " + rs.getString("pays"));
        return c;
    }

    // ---------- COMMANDES D'UN CLIENT (ecran 5 : Mes commandes) ----------
    // AJOUT : on lit en plus la date et le montant total (avant : id + statut seulement)
    public ArrayList<Commande> trouverParClient(int idClient) throws SQLException {
        ArrayList<Commande> liste = new ArrayList<>();
        String sql = "SELECT " + COLONNES + TABLES
                + "WHERE c.id_client = ? ORDER BY c.id_commande";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idClient);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    // ---------- AJOUT : ADMIN - TOUTES LES COMMANDES (ecran 6) ----------
    public ArrayList<Commande> trouverToutes() throws SQLException {
        ArrayList<Commande> liste = new ArrayList<>();
        // les plus recentes d'abord
        String sql = "SELECT " + COLONNES + TABLES + "ORDER BY c.id_commande DESC";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(lire(rs));
            }
        }
        return liste;
    }

    // ---------- AJOUT : ADMIN - UNE COMMANDE PAR SON ID (detail) ----------
    public Commande trouverParId(int idCommande) throws SQLException {
        String sql = "SELECT " + COLONNES + TABLES + "WHERE c.id_commande = ?";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }
}
