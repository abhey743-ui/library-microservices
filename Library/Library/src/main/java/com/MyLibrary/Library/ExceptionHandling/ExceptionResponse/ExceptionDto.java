package com.MyLibrary.Library.ExceptionHandling.ExceptionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExceptionDto {

    private HttpStatus httpStatus;
    private String message;

}
