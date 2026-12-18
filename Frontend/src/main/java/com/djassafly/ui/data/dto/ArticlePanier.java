package com.djassafly.ui.data.dto;

public record ArticlePanier(
        String lien,
        String nom,
        String couleur,
        String taille,
        int prix,
        int quantite
) {
}
