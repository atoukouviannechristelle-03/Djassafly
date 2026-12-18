package com.djassafly.ui.data;

import com.djassafly.ui.data.dto.CommandeRow;
import com.djassafly.ui.data.dto.StatCardData;

import java.util.List;

public interface CommandeFacade {
    List<CommandeRow> commandes();

    List<StatCardData> statistiques();

    void ajouterArticle(String url, String nom, String taille,
                        String couleur, int quantite, String prixEur);
}
