package com.company.workshop.finalwarroom;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepository extends JpaRepository<LeadEntity, Long> {
    boolean existsByEmailIgnoreCase(String email);

    long countByStatus(LeadEntity.Status status);
}
