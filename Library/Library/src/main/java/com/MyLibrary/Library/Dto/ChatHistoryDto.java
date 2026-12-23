package com.MyLibrary.Library.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(
        description = "This is the dto sent as as result it holds the chat history of the user",
        name = "chatHistory"
)
public class ChatHistoryDto {
    @Schema(
            description = """
                    This holds the different kind  of messages such as 
                    'assistant' and 'user' as a key and the value holds the exact messages
                    """
    )
    List<Map<String,String>> messages;

}
