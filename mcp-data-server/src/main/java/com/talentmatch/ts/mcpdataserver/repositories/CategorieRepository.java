package com.talentmatch.ts.mcpdataserver.repositories;

import com.talentmatch.ts.mcpdataserver.entites.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    //derif query
    //ajouter produit
    //service
    //controlleur
    //test swaqer

}