package com.placemant_team.agent_system.compny_db;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company_Entity, Long> {

    Optional<Company_Entity> findByEmail(String email);

    boolean existsByEmail(String email);
}