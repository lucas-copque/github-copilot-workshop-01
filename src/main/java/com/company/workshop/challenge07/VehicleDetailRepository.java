package com.company.workshop.challenge07;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleDetailRepository extends JpaRepository<VehicleDetailRepository.Detail, Long> {

    @Entity
    @Getter
    @Setter
    @NoArgsConstructor
    class Detail {
        @Id
        @GeneratedValue
        Long id;

        String plate;
        String detail;
    }
}
