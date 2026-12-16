package com.talentmatch.ts.mcpdataserver.tools;

import com.talentmatch.ts.mcpdataserver.entity.Competence;
import com.talentmatch.ts.mcpdataserver.repository.CompetenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CompetenceTools {

    private final CompetenceRepository competenceRepository;

    @McpTool(name = "listCompetences", description = "Liste toutes les compétences de la table competences.")
    @Transactional(readOnly = true)
    public List<Competence> listCompetences() {
        return competenceRepository.findAll();
    }

    @McpTool(name = "getCompetence", description = "Récupère une compétence par son identifiant.")
    @Transactional(readOnly = true)
    public Competence getCompetence(@McpToolParam(description = "Identifiant de la compétence") long id) {
        return competenceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Compétence introuvable : " + id));
    }

    @McpTool(name = "createCompetence", description = "Crée une compétence ; le nom doit être unique.")
    @Transactional
    public Competence createCompetence(
            @McpToolParam(description = "Nom de la compétence") String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("nom est obligatoire");
        if (competenceRepository.existsByNomIgnoreCase(nom.trim())) {
            throw new IllegalArgumentException("Compétence déjà existante : " + nom);
        }

        Competence competence = Competence.builder().nom(nom.trim()).build();
        return competenceRepository.saveAndFlush(competence);
    }

    @McpTool(name = "updateCompetence", description = "Renomme une compétence.")
    @Transactional
    public Competence updateCompetence(
            @McpToolParam(description = "Identifiant de la compétence") long id,
            @McpToolParam(description = "Nouveau nom") String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("nom est obligatoire");
        Competence competence = getCompetence(id);
        competence.setNom(nom.trim());
        return competenceRepository.save(competence);
    }

    @McpTool(name = "deleteCompetence", description = "Supprime une compétence par son identifiant.")
    @Transactional
    public boolean deleteCompetence(@McpToolParam(description = "Identifiant de la compétence") long id) {
        if (!competenceRepository.existsById(id)) return false;
        competenceRepository.deleteById(id);
        competenceRepository.flush();
        return true;
    }
}
