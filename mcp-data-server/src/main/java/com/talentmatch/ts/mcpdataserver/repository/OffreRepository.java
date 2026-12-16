package com.talentmatch.ts.mcpdataserver.repository;

import com.talentmatch.ts.mcpdataserver.entity.Offre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OffreRepository extends JpaRepository<Offre, Long> {

    List<Offre> findByTitreContainingIgnoreCase(String titre);

    List<Offre> findByEntrepriseContainingIgnoreCase(String entreprise);
}
