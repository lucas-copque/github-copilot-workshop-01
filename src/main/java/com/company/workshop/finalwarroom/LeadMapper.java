package com.company.workshop.finalwarroom;

import org.springframework.stereotype.Component;

@Component
public class LeadMapper {

    public LeadDTO toDto(LeadEntity entity) {
        return new LeadDTO(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getSource(),
                entity.getStatus()
        );
    }

    public LeadEntity toEntity(LeadDTO dto) {
        return LeadEntity.builder()
                .id(dto.id())
                .name(dto.name())
                .email(dto.email())
                .source(dto.source())
                .status(dto.status() == null ? LeadEntity.Status.NEW : dto.status())
                .build();
    }
}
