package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.CartFacade;
import com.djassafly.ui.data.dto.ArticlePanier;

import java.util.ArrayList;
import java.util.List;

public final class MockCartFacade implements CartFacade {
    private final List<ArticlePanier> articles = new ArrayList<>(List.of(
            new ArticlePanier("https://exemple.ci/robe", "Robe", "noire", "M", 125000, 1),
            new ArticlePanier("https://exemple.ci/sac", "Sac", "beige", "U", 177500, 1)));

    @Override
    public List<ArticlePanier> articles() {
        return List.copyOf(articles);
    }

    @Override
    public void ajouter(ArticlePanier article) {
        articles.add(article);
    }

    @Override
    public void retirer(int index) {
        if (index >= 0 && index < articles.size()) articles.remove(index);
    }

    @Override
    public void vider() {
        articles.clear();
    }

    @Override
    public int fraisService(int totalArticles) {
        return (int) Math.round(totalArticles * 10.0 / 100.0) + 500;
    }
}
