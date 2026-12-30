package com.capg.mentor.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityDto {
    private Long id;
    private Long mentorId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
