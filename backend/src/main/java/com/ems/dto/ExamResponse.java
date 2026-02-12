package com.ems.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponse {
    private Long id;
    private String title;
    private Long examTypeId;
    private String examTypeName;
    private Long subjectId;
    private String subjectName;
    private Long periodId;
    private String periodName;
    private String date;
    private String time;
    private Integer duration;
    private Integer totalMarks;
    private Integer passingMarks;
    private String instructions;
    private String status;
}
