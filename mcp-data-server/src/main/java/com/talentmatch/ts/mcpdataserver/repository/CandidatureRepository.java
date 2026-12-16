package com.talentmatch.ts.mcpdataserver.repository;

import com.talentmatch.ts.mcpdataserver.entity.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByCandidatId(long candidatId);

    List<Candidature> findByOffreId(long offreId);

    List<Candidature> findByStatut(String statut);

    Optional<Candidature> findByCandidatIdAndOffreId(long candidatId, long offreId);

    boolean existsByCandidatIdAndOffreId(long candidatId, long offreId);
}
