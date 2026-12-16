package com.talentmatch.ts.mcpdataserver;

import com.talentmatch.ts.mcpdataserver.entity.Candidat;
import com.talentmatch.ts.mcpdataserver.repository.CandidatRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
// Hibernate ne doit gérer que les 4 tables TalentMatch (les entités "catalogue"
// du package entites restent conservées mais ne génèrent pas de tables).
@EntityScan(basePackageClasses = Candidat.class)
// Seuls les repositories des 4 tables sont activés.
@EnableJpaRepositories(basePackageClasses = CandidatRepository.class)
public class McpDataServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpDataServerApplication.class, args);
    }

}
