package com.djassafly.ui.data;

import com.djassafly.ui.data.dto.CommandeRow;

import java.util.List;

public interface TransitaireFacade {
    List<CommandeRow> colis();

    void mettreAJour(String numeroCommande, String statut);
}
