package com.djassafly.ui.data;

import com.djassafly.ui.data.dto.ClientRow;
import com.djassafly.ui.data.dto.CommandeRow;
import com.djassafly.ui.data.dto.PaymentRow;
import com.djassafly.ui.data.dto.TransitaireRow;

import java.util.List;

public interface AdminFacade {
    List<CommandeRow> commandes();

    List<PaymentRow> paiements();

    List<TransitaireRow> transitaires();

    List<ClientRow> clients();

    void ajouterTransitaire(TransitaireRow transitaire);
}
