package com.ems.service;

import com.ems.dto.ExamRequest;
import com.ems.dto.ExamResponse;
import com.ems.entity.*;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.ExamRepository;
import com.ems.repository.ExamTypeRepository;
import com.ems.repository.ExamTimePeriodRepository;
import com.ems.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamTypeRepository examTypeRepository;
    private final SubjectRepository subjectRepository;
    private final ExamTimePeriodRepository periodRepository;

    @Transactional(readOnly = true)
    public List<ExamResponse> getAll() {
        return examRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExamResponse getById(Long id) {
        return toResponse(examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id)));
    }

    @Transactional
    public ExamResponse create(ExamRequest request) {
        ExamType examType = examTypeRepository.findById(request.getExamTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam Type not found with id: " + request.getExamTypeId()));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));
        ExamTimePeriod period = periodRepository.findById(request.getPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam Time Period not found with id: " + request.getPeriodId()));

        Exam exam = Exam.builder()
                .title(request.getTitle())
                .examType(examType)
                .subject(subject)
                .examTimePeriod(period)
                .examDate(LocalDate.parse(request.getDate()))
                .examTime(request.getTime())
                .duration(request.getDuration())
                .totalMarks(request.getTotalMarks())
                .passingMarks(request.getPassingMarks())
                .instructions(request.getInstructions())
                .status(ExamStatus.SCHEDULED)
                .build();

        return toResponse(examRepository.save(exam));
    }

    @Transactional
    public ExamResponse update(Long id, ExamRequest request) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));

        ExamType examType = examTypeRepository.findById(request.getExamTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam Type not found"));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        ExamTimePeriod period = periodRepository.findById(request.getPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam Time Period not found"));

        exam.setTitle(request.getTitle());
        exam.setExamType(examType);
        exam.setSubject(subject);
        exam.setExamTimePeriod(period);
        exam.setExamDate(LocalDate.parse(request.getDate()));
        exam.setExamTime(request.getTime());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setInstructions(request.getInstructions());

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            exam.setStatus(ExamStatus.valueOf(request.getStatus().toUpperCase()));
        }

        return toResponse(examRepository.save(exam));
    }

    @Transactional
    public void delete(Long id) {
        if (!examRepository.existsById(id)) {
            throw new ResourceNotFoundException("Exam not found with id: " + id);
        }
        examRepository.deleteById(id);
    }

    private ExamResponse toResponse(Exam exam) {
        return ExamResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .examTypeId(exam.getExamType().getId())
                .examTypeName(exam.getExamType().getName())
                .subjectId(exam.getSubject().getId())
                .subjectName(exam.getSubject().getName())
                .periodId(exam.getExamTimePeriod().getId())
                .periodName(exam.getExamTimePeriod().getName())
                .date(exam.getExamDate().toString())
                .time(exam.getExamTime())
                .duration(exam.getDuration())
                .totalMarks(exam.getTotalMarks())
                .passingMarks(exam.getPassingMarks())
                .instructions(exam.getInstructions())
                .status(exam.getStatus().name().toLowerCase())
                .build();
    }
}
