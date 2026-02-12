package com.ems.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamTypeDto {
    private Long id;
    private String name;
    private String description;
}
