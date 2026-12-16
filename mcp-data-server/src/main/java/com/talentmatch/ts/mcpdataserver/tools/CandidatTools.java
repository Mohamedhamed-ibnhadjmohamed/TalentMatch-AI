package com.talentmatch.ts.mcpdataserver.tools;

import com.talentmatch.ts.mcpdataserver.entity.Candidat;
import com.talentmatch.ts.mcpdataserver.repository.CandidatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CandidatTools {

    private final CandidatRepository candidatRepository;

    @McpTool(name = "listCandidats", description = "Liste tous les candidats de la table candidats.")
    @Transactional(readOnly = true)
    public List<Candidat> listCandidats() {
        return candidatRepository.findAll();
    }

    @McpTool(name = "getCandidat", description = "Récupère un candidat par son identifiant.")
    @Transactional(readOnly = true)
    public Candidat getCandidat(@McpToolParam(description = "Identifiant du candidat") long id) {
        return candidatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Candidat introuvable : " + id));
    }

    @McpTool(name = "createCandidat", description = "Crée un candidat ; l'email doit être unique.")
    @Transactional
    public Candidat createCandidat(
            @McpToolParam(description = "Nom") String nom,
            @McpToolParam(description = "Prénom") String prenom,
            @McpToolParam(description = "Email unique") String email,
            @McpToolParam(description = "Téléphone", required = false) String telephone,
            @McpToolParam(description = "URL du CV", required = false) String cvUrl) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("nom est obligatoire");
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("prenom est obligatoire");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email est obligatoire");
        if (candidatRepository.existsByEmail(email.trim())) {
            throw new IllegalArgumentException("Email déjà utilisé : " + email);
        }

        Candidat candidat = Candidat.builder()
                .nom(nom.trim())
                .prenom(prenom.trim())
                .email(email.trim())
                .telephone(telephone)
                .cvUrl(cvUrl)
                .build();
        return candidatRepository.saveAndFlush(candidat);
    }

    @McpTool(name = "updateCandidat", description = "Met à jour les champs renseignés d'un candidat.")
    @Transactional
    public Candidat updateCandidat(
            @McpToolParam(description = "Identifiant du candidat") long id,
            @McpToolParam(description = "Nom", required = false) String nom,
            @McpToolParam(description = "Prénom", required = false) String prenom,
            @McpToolParam(description = "Email", required = false) String email,
            @McpToolParam(description = "Téléphone", required = false) String telephone,
            @McpToolParam(description = "URL du CV", required = false) String cvUrl) {
        Candidat candidat = getCandidat(id);
        if (nom != null && !nom.isBlank()) candidat.setNom(nom.trim());
        if (prenom != null && !prenom.isBlank()) candidat.setPrenom(prenom.trim());
        if (email != null && !email.isBlank()) candidat.setEmail(email.trim());
        if (telephone != null) candidat.setTelephone(telephone);
        if (cvUrl != null) candidat.setCvUrl(cvUrl);
        return candidatRepository.save(candidat);
    }

    @McpTool(name = "deleteCandidat", description = "Supprime un candidat par son identifiant.")
    @Transactional
    public boolean deleteCandidat(@McpToolParam(description = "Identifiant du candidat") long id) {
        if (!candidatRepository.existsById(id)) return false;
        candidatRepository.deleteById(id);
        candidatRepository.flush();
        return true;
    }
}
