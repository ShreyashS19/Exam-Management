package com.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Exam type is required")
    private Long examTypeId;

    @NotNull(message = "Subject is required")
    private Long subjectId;

    @NotNull(message = "Period is required")
    private Long periodId;

    @NotBlank(message = "Date is required")
    private String date;

    @NotBlank(message = "Time is required")
    private String time;

    @NotNull(message = "Duration is required")
    private Integer duration;

    @NotNull(message = "Total marks is required")
    private Integer totalMarks;

    @NotNull(message = "Passing marks is required")
    private Integer passingMarks;

    private String instructions;
    private String status;
}
