package com.company.workshop.challenge02;

import java.util.List;
import java.util.NoSuchElementException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository repository;
    private final LeadMapper mapper;

    @Transactional(readOnly = true)
    public List<LeadDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public LeadDTO create(LeadDTO dto) {
        // TODO: pedir ao Copilot uma validação de e-mail duplicado com exceção de domínio.
        if (repository.existsByEmailIgnoreCase(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado");
        }
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Transactional
    public LeadDTO updateStatus(Long id, LeadEntity.Status status) {
        // TODO: discutir transições válidas e auditoria com o Copilot.
        LeadEntity entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lead não encontrado"));
        entity.setStatus(status);
        return mapper.toDto(entity);
    }
}
