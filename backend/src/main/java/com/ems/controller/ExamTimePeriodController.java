package com.ems.controller;

import com.ems.dto.ApiResponse;
import com.ems.dto.ExamTimePeriodDto;
import com.ems.service.ExamTimePeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/periods")
@RequiredArgsConstructor
public class ExamTimePeriodController {

    private final ExamTimePeriodService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamTimePeriodDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamTimePeriodDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(service.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExamTimePeriodDto>> create(@RequestBody ExamTimePeriodDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Exam period created", service.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamTimePeriodDto>> update(@PathVariable Long id, @RequestBody ExamTimePeriodDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Exam period updated", service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Exam period deleted", null));
    }
}
