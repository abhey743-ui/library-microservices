package com.MyLibrary.Library.ExceptionHandling.GlobalExceptionHandling;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMCallException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMEmptyResponseException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMRequestRejectedException;
import com.MyLibrary.Library.ExceptionHandling.ExceptionResponse.ExceptionDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpServerErrorException;
import java.io.IOException;
import java.sql.Time;
import java.util.concurrent.TimeoutException;


@ControllerAdvice
public class GlobalExceptionHandling {

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ExceptionDto> timeOneException(TimeoutException ex){
               ExceptionDto exceptionDto= ExceptionDto.builder()

                       .message("Please try again later")
                       .httpStatus(HttpStatus.GATEWAY_TIMEOUT)
                       .build();

              return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                      .body(exceptionDto);
    }

    @ExceptionHandler(IOException.class)
  public ResponseEntity<ExceptionDto> ioException(IOException ex){
          ExceptionDto exceptionDto= ExceptionDto
                  .builder()
                  .message("There is a issue please try again")
                  .httpStatus(HttpStatus.BAD_GATEWAY)
                  .build();
          return ResponseEntity.status(502)
                  .body(exceptionDto);
  }
  @ExceptionHandler(LLMEmptyResponseException.class)
  public ResponseEntity<ExceptionDto>llmEmptyResponseException(LLMEmptyResponseException ex){
           ExceptionDto exceptionDto= ExceptionDto.builder().message(ex.getMessage())
                   .httpStatus(HttpStatus.NO_CONTENT)
                   .build();
           return ResponseEntity.status(204)
                   .body(exceptionDto);
  }
    @ExceptionHandler(LLMCallException.class)
    public ResponseEntity<ExceptionDto>llmCallException(LLMCallException ex){
        ExceptionDto exceptionDto= ExceptionDto.builder().message(ex.getMessage())
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .build();
        return ResponseEntity.status(500)
                .body(exceptionDto);
    }
    @ExceptionHandler(LLMRequestRejectedException.class)
    public ResponseEntity<ExceptionDto>llmCallException(LLMRequestRejectedException ex){
        ExceptionDto exceptionDto= ExceptionDto.builder().message(ex.getMessage())
                .httpStatus(HttpStatus.BAD_REQUEST)
                .build();
        return ResponseEntity.status(400)
                .body(exceptionDto);

    }
}
