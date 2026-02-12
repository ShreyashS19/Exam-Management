package com.ems.service;

import com.ems.dto.ExamTimePeriodDto;
import com.ems.entity.ExamTimePeriod;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.ExamTimePeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamTimePeriodService {

    private final ExamTimePeriodRepository repository;

    public List<ExamTimePeriodDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public ExamTimePeriodDto getById(Long id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam Time Period not found with id: " + id)));
    }

    public ExamTimePeriodDto create(ExamTimePeriodDto dto) {
        ExamTimePeriod entity = ExamTimePeriod.builder()
                .name(dto.getName())
                .startDate(LocalDate.parse(dto.getStartDate()))
                .endDate(LocalDate.parse(dto.getEndDate()))
                .build();
        return toDto(repository.save(entity));
    }

    public ExamTimePeriodDto update(Long id, ExamTimePeriodDto dto) {
        ExamTimePeriod entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam Time Period not found with id: " + id));
        entity.setName(dto.getName());
        entity.setStartDate(LocalDate.parse(dto.getStartDate()));
        entity.setEndDate(LocalDate.parse(dto.getEndDate()));
        return toDto(repository.save(entity));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Exam Time Period not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private ExamTimePeriodDto toDto(ExamTimePeriod entity) {
        return ExamTimePeriodDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .startDate(entity.getStartDate().toString())
                .endDate(entity.getEndDate().toString())
                .build();
    }
}
