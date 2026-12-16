package com.talentmatch.ts.agentclient.services;

import com.talentmatch.ts.agentclient.entites.Produit;

import java.util.List;

public interface IServiceProduit {
    void ajouterProduit(Produit p);
    void supprimerProduit(long id );
    void modifierProduit(long id , Produit p);
    Produit getProduit(long id);
    List<Produit> getAllProduit();
    List<Produit> getProduitsParMC(String mc);

}
