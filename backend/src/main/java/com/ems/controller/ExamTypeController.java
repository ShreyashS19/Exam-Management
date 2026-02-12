package com.ems.controller;

import com.ems.dto.ApiResponse;
import com.ems.dto.ExamTypeDto;
import com.ems.service.ExamTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/exam-types")
@RequiredArgsConstructor
public class ExamTypeController {

    private final ExamTypeService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamTypeDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamTypeDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(service.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExamTypeDto>> create(@RequestBody ExamTypeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Exam type created", service.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamTypeDto>> update(@PathVariable Long id, @RequestBody ExamTypeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Exam type updated", service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Exam type deleted", null));
    }
}
