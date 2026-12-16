
package com.talentmatch.ts.agentclient.services;

import com.talentmatch.ts.agentclient.entites.Categorie;

import java.util.List;

public interface IServiceCategorie {
    Categorie ajouterCategorie(Categorie categorie);
    Categorie modifierCategorie(Categorie categorie);
    void supprimerCategorie(Long id);
    Categorie getCategorie(Long id);
    List<Categorie> getAllCategories();
}
