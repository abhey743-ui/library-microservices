package com.MyLibraryServer.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetStudentBookingDto {
    private Long studentId;
    private Long bookId;
    private LocalDateTime bookingDateTime;
    private String status;
    private LocalDateTime returnedDateTime;
}
