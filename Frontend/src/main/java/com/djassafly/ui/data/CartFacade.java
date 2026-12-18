package com.djassafly.ui.data;

import com.djassafly.ui.data.dto.ArticlePanier;

import java.util.List;

public interface CartFacade {
    List<ArticlePanier> articles();

    void ajouter(ArticlePanier article);

    void retirer(int index);

    void vider();

    int fraisService(int totalArticles);
}
