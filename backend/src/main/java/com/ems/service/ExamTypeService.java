package com.ems.service;

import com.ems.dto.ExamTypeDto;
import com.ems.entity.ExamType;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.ExamTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamTypeService {

    private final ExamTypeRepository repository;

    public List<ExamTypeDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public ExamTypeDto getById(Long id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam Type not found with id: " + id)));
    }

    public ExamTypeDto create(ExamTypeDto dto) {
        ExamType entity = ExamType.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        return toDto(repository.save(entity));
    }

    public ExamTypeDto update(Long id, ExamTypeDto dto) {
        ExamType entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam Type not found with id: " + id));
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        return toDto(repository.save(entity));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Exam Type not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private ExamTypeDto toDto(ExamType entity) {
        return ExamTypeDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .build();
    }
}
