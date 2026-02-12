package com.ems.service;

import com.ems.dto.SubjectDto;
import com.ems.entity.Subject;
import com.ems.exception.BadRequestException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository repository;

    public List<SubjectDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public SubjectDto getById(Long id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + id)));
    }

    public SubjectDto create(SubjectDto dto) {
        if (repository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Subject code already exists: " + dto.getCode());
        }
        Subject entity = Subject.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .description(dto.getDescription())
                .build();
        return toDto(repository.save(entity));
    }

    public SubjectDto update(Long id, SubjectDto dto) {
        Subject entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + id));
        if (!entity.getCode().equals(dto.getCode()) && repository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Subject code already exists: " + dto.getCode());
        }
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setDescription(dto.getDescription());
        return toDto(repository.save(entity));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Subject not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private SubjectDto toDto(Subject entity) {
        return SubjectDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .description(entity.getDescription())
                .build();
    }
}
