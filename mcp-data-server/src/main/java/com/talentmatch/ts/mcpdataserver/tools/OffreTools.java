package com.talentmatch.ts.mcpdataserver.tools;

import com.talentmatch.ts.mcpdataserver.entity.Offre;
import com.talentmatch.ts.mcpdataserver.repository.OffreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OffreTools {

    private final OffreRepository offreRepository;

    @McpTool(name = "listOffres", description = "Liste toutes les offres de la table offres.")
    @Transactional(readOnly = true)
    public List<Offre> listOffres() {
        return offreRepository.findAll();
    }

    @McpTool(name = "getOffre", description = "Récupère une offre par son identifiant.")
    @Transactional(readOnly = true)
    public Offre getOffre(@McpToolParam(description = "Identifiant de l'offre") long id) {
        return offreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable : " + id));
    }

    @McpTool(name = "createOffre", description = "Crée une offre d'emploi.")
    @Transactional
    public Offre createOffre(
            @McpToolParam(description = "Titre") String titre,
            @McpToolParam(description = "Description", required = false) String description,
            @McpToolParam(description = "Entreprise", required = false) String entreprise,
            @McpToolParam(description = "Localisation", required = false) String localisation) {
        if (titre == null || titre.isBlank()) throw new IllegalArgumentException("titre est obligatoire");

        Offre offre = Offre.builder()
                .titre(titre.trim())
                .description(description)
                .entreprise(entreprise)
                .localisation(localisation)
                .build();
        return offreRepository.saveAndFlush(offre);
    }

    @McpTool(name = "updateOffre", description = "Met à jour les champs renseignés d'une offre.")
    @Transactional
    public Offre updateOffre(
            @McpToolParam(description = "Identifiant de l'offre") long id,
            @McpToolParam(description = "Titre", required = false) String titre,
            @McpToolParam(description = "Description", required = false) String description,
            @McpToolParam(description = "Entreprise", required = false) String entreprise,
            @McpToolParam(description = "Localisation", required = false) String localisation) {
        Offre offre = getOffre(id);
        if (titre != null && !titre.isBlank()) offre.setTitre(titre.trim());
        if (description != null) offre.setDescription(description);
        if (entreprise != null) offre.setEntreprise(entreprise);
        if (localisation != null) offre.setLocalisation(localisation);
        return offreRepository.save(offre);
    }

    @McpTool(name = "deleteOffre", description = "Supprime une offre par son identifiant.")
    @Transactional
    public boolean deleteOffre(@McpToolParam(description = "Identifiant de l'offre") long id) {
        if (!offreRepository.existsById(id)) return false;
        offreRepository.deleteById(id);
        offreRepository.flush();
        return true;
    }
}
