package com.talentmatch.ts.agentclient.services;

import com.talentmatch.ts.agentclient.entites.Produit;
import com.talentmatch.ts.agentclient.repositories.ProduitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceProduitTest {

    @Mock
    private ProduitRepository produitRepository;

    private ServiceProduit serviceProduit;

    @BeforeEach
    void setUp() {
        serviceProduit = new ServiceProduit(produitRepository);
    }

    @Test
    void ajouterProduit_sauvegardeLeProduit() {
        Produit produit = Produit.builder().nom("Clavier").prix(50.0).qte(3).build();

        serviceProduit.ajouterProduit(produit);

        verify(produitRepository).save(produit);
    }

    @Test
    void getProduit_inconnu_leveUneException() {
        when(produitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceProduit.getProduit(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getProduitsParMC_delegueAuRepository() {
        Produit produit = Produit.builder().nom("Clavier").prix(50.0).qte(3).build();
        when(produitRepository.findByNomContaining("clav")).thenReturn(List.of(produit));

        assertThat(serviceProduit.getProduitsParMC("clav")).containsExactly(produit);
    }
}
