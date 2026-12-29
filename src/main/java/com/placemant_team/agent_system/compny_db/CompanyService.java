package com.placemant_team.agent_system.compny_db;

import com.placemant_team.agent_system.compny_db.CompanyRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company_Entity create(String companyName, String email) {
        if (companyRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        return (Company_Entity) companyRepository.save(new Company_Entity(companyName, email));
    }

    public List<Company_Entity> findAll() {
        return companyRepository.findAll();
    }

    public Optional<Company_Entity> findById(Long id) {
        return companyRepository.findById(id);
    }

    public Optional<Company_Entity> findByEmail(String email) {
        return companyRepository.findByEmail(email);
    }

    public Company_Entity updateompleted(Long id) throws Throwable {
        Company_Entity company = (Company_Entity) companyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Company not found: " + id));
        company.setCompletedAt(LocalDateTime.now());
        return (Company_Entity) companyRepository.save(company);
    }

    public void delete(Long id) {
        companyRepository.deleteById(id);
    }
}