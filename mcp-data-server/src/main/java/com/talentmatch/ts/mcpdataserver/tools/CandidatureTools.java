package com.talentmatch.ts.mcpdataserver.tools;

import com.talentmatch.ts.mcpdataserver.entity.Candidat;
import com.talentmatch.ts.mcpdataserver.entity.Candidature;
import com.talentmatch.ts.mcpdataserver.entity.Offre;
import com.talentmatch.ts.mcpdataserver.repository.CandidatRepository;
import com.talentmatch.ts.mcpdataserver.repository.CandidatureRepository;
import com.talentmatch.ts.mcpdataserver.repository.OffreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CandidatureTools {

    private final CandidatureRepository candidatureRepository;
    private final CandidatRepository candidatRepository;
    private final OffreRepository offreRepository;

    @McpTool(name = "listCandidatures", description = "Liste toutes les candidatures de la table candidatures.")
    @Transactional(readOnly = true)
    public List<Candidature> listCandidatures() {
        return candidatureRepository.findAll();
    }

    @McpTool(name = "getCandidature", description = "Récupère une candidature par son identifiant.")
    @Transactional(readOnly = true)
    public Candidature getCandidature(@McpToolParam(description = "Identifiant de la candidature") long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable : " + id));
    }

    @McpTool(name = "createCandidature", description = "Crée une candidature reliant un candidat à une offre.")
    @Transactional
    public Candidature createCandidature(
            @McpToolParam(description = "Identifiant du candidat") long candidatId,
            @McpToolParam(description = "Identifiant de l'offre") long offreId,
            @McpToolParam(description = "Score de matching", required = false) Double scoreMatching,
            @McpToolParam(description = "Statut", required = false) String statut) {
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new IllegalArgumentException("Candidat introuvable : " + candidatId));
        Offre offre = offreRepository.findById(offreId)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable : " + offreId));
        if (candidatureRepository.existsByCandidatIdAndOffreId(candidatId, offreId)) {
            throw new IllegalArgumentException("Candidature déjà existante pour ce candidat et cette offre");
        }

        Candidature candidature = Candidature.builder()
                .candidat(candidat)
                .offre(offre)
                .scoreMatching(scoreMatching)
                .statut(statut)
                .build();
        return candidatureRepository.saveAndFlush(candidature);
    }

    @McpTool(name = "updateCandidature", description = "Met à jour le score et le statut d'une candidature.")
    @Transactional
    public Candidature updateCandidature(
            @McpToolParam(description = "Identifiant de la candidature") long id,
            @McpToolParam(description = "Score de matching", required = false) Double scoreMatching,
            @McpToolParam(description = "Statut", required = false) String statut) {
        Candidature candidature = getCandidature(id);
        if (scoreMatching != null) candidature.setScoreMatching(scoreMatching);
        if (statut != null) candidature.setStatut(statut);
        return candidatureRepository.save(candidature);
    }

    @McpTool(name = "deleteCandidature", description = "Supprime une candidature par son identifiant.")
    @Transactional
    public boolean deleteCandidature(@McpToolParam(description = "Identifiant de la candidature") long id) {
        if (!candidatureRepository.existsById(id)) return false;
        candidatureRepository.deleteById(id);
        candidatureRepository.flush();
        return true;
    }
}
