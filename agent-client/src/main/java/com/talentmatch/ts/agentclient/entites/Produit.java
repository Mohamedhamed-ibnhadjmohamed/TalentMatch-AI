package com.talentmatch.ts.agentclient.entites;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Produit {

    @Id
    private Long id1;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private double prix;
    private int qte;

    @JoinColumn(name = "categorie_id")
    @ManyToOne
    private Categorie categorie;
}