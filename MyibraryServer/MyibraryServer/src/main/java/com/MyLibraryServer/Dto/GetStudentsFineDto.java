package com.MyLibraryServer.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetStudentsFineDto {
    private Long studentId;
    private Long bookId;
    private String reason;
    private Double fine;
    private String status;
}
