package com.MyLibrary.Library.Dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(
        name="ChatBotResponse",
        description = "This is used as a chatBot result Dto"
)
public class LlmResponseDto {

    @Schema(
            description = "This is the audio bytes the ChatBot Sent"
    )

    private byte[] audio;
    @Schema(
       description = "This  is the testData that the ChatBot send as a result of the query"
    )
    private String textData;
    @Schema(
            description = "This is the  query the user asked"
    )
   private String userQuery;
    @Schema(
            description = "This is the audio content type describes the type of the audio sent by the chatBot"
    )
   private String audioContentType;

}
