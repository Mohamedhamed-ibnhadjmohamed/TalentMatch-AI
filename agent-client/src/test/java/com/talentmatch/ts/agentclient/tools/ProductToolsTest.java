package com.talentmatch.ts.agentclient.tools;

import com.talentmatch.ts.agentclient.entites.Produit;
import com.talentmatch.ts.agentclient.repositories.ProduitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductToolsTest {

    @Mock
    private ProduitRepository produitRepository;

    private ProductTools productTools;

    @BeforeEach
    void setUp() {
        productTools = new ProductTools(produitRepository);
    }

    @Test
    void createProduct_valide_estEnregistre() {
        when(produitRepository.save(any(Produit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produit produit = productTools.createProduct("Souris", 25.0, 4);

        assertThat(produit.getNom()).isEqualTo("Souris");
        assertThat(produit.getPrix()).isEqualTo(25.0);
        assertThat(produit.getQte()).isEqualTo(4);
    }

    @Test
    void createProduct_prixNegatif_estRefuse() {
        assertThatThrownBy(() -> productTools.createProduct("Souris", -1.0, 4))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getCatalogueStatistics_calculeLesStatistiques() {
        Produit moinsCher = Produit.builder().nom("A").prix(10.0).qte(1).build();
        Produit plusCher = Produit.builder().nom("B").prix(20.0).qte(1).build();
        when(produitRepository.findAll()).thenReturn(List.of(moinsCher, plusCher));

        Map<String, Object> stats = productTools.getCatalogueStatistics();

        assertThat(stats)
                .containsEntry("total", 2L)
                .containsEntry("moyenne", 15.0)
                .containsEntry("min", moinsCher)
                .containsEntry("max", plusCher);
    }
}
