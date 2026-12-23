package com.MyLibrary.Library.Controller;
import com.MyLibrary.Library.ChatHistryService.ChatHistoryService;
import com.MyLibrary.Library.ChatService.ChatService;
import com.MyLibrary.Library.Dto.ChatHistoryDto;
import com.MyLibrary.Library.Dto.LlmResponseDto;
import com.MyLibrary.Library.Dto.SimpleChatDto;
import com.MyLibrary.Library.ExceptionHandling.ExceptionResponse.ExceptionDto;
import com.MyLibrary.Library.GraphCompileConfig.GraphConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.bsc.langgraph4j.GraphStateException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@Tag(name = "Chat bot controller", description = "This is the chatbot controller")
public class Controller {

   private ChatService chatService;
   private ChatHistoryService chatHistoryService;

      @Operation(description = """
                This is the method to perform the chat with the Chat Bot.
              """
              ,summary = "This method only take normal query as a parameter and the communication is text based"
              ,security= @SecurityRequirement(
                      name = "bearerToken"

                 )
      )
      @ApiResponses({
              @ApiResponse(
                     description = "HTTP Status OK"
                      ,responseCode = "200"
              ),
              @ApiResponse(
                      description = "Error",
                      content = @Content(
                              schema = @Schema(implementation = ExceptionDto.class)
                      )
              )
      })
     @GetMapping("/chat")
     public ResponseEntity<SimpleChatDto> chat(@RequestParam("q") String query) throws GraphStateException {
         SimpleChatDto result =  chatService.chat(query);
         return  ResponseEntity.status(HttpStatus.OK).body(result);

     }
     @Operation(description = "This method fetch all the user previous history",
                summary = """
                        This method fetches all the previous communication history and it takes 
                        no arguments as input.
                   
                        """
             ,security= @SecurityRequirement(
             name = "bearerToken"

     )
         )
     @ApiResponses({
             @ApiResponse(
                     responseCode = "200",
                     description = "HTTP Status OK"
             ),

             @ApiResponse(
                     description = "Error",
                     content = @Content(
                             schema = @Schema(implementation = ExceptionDto.class)
                     ))
     }
             )

     @GetMapping("/chat/history")
    public ResponseEntity<ChatHistoryDto> getHistory(){
           ChatHistoryDto result =   chatHistoryService.getHistory();
           return ResponseEntity.status(HttpStatus.OK).body(result);

     }
     @Operation(
             description = "This method is used to communicate with the LLM ChatBot ",
             summary = """
                      This method is used to communicate with the chatbot and this method takes the speech 
                      as a input and returns the LlmResponseDto
                     """
             ,security= @SecurityRequirement(
             name = "bearerToken"

     )
     )
     @ApiResponses({

             @ApiResponse(
                     responseCode = "200",
                     description = "HTTP Status OK"
             )
             ,
             @ApiResponse(
                     description = "Error",
                     content = @Content(
                             schema = @Schema(implementation = ExceptionDto.class)
                     ))
     }
     )
     @PostMapping(value = "/chat/speech",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
     public ResponseEntity<LlmResponseDto> chatSpeech(@RequestParam("s")MultipartFile speech) throws IOException {
         LlmResponseDto result = chatService.speechChat(speech);
         return ResponseEntity.status(HttpStatus.OK).body(result);
     }

}
