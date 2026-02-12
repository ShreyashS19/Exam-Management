package com.ems.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamTimePeriodDto {
    private Long id;
    private String name;
    private String startDate;
    private String endDate;
}
