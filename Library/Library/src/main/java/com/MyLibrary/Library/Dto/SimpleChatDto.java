package com.MyLibrary.Library.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Schema(
        name = "simpleChat",
        description = "This is the dto used as a result for chatbot simple text chatting"
)
public class SimpleChatDto {
    @Schema(
            description = "This is the message type it can be only 'assistant'"
            ,example = "assistant"
    )
    private String messageType;
    @Schema(
            description = "This is the content the chatbot send as a result of the question the user asked"
    )
    private String content;
}
