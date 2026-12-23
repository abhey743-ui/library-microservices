package com.MyLibrary.Library.ChatHistryService;
import com.MyLibrary.Library.Dto.ChatHistoryDto;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import lombok.AllArgsConstructor;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.RunnableConfig;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@AllArgsConstructor
public class ChatHistoryService {
    private CompiledGraph<GraphAgentState> compiledGraph;

    public ChatHistoryDto getHistory(){
        RunnableConfig config =RunnableConfig.builder()
                .threadId("admin")
                .build();

        var snapshot = compiledGraph.lastStateOf(config);
        List<Message> messages = snapshot
                .flatMap(state -> state.state().getAllMessage())
                .orElse(Collections.emptyList());

        List<Map<String, String>> history = messages.stream()
                .map(message -> Map.of(
                        "role", message.getMessageType()
                                .name().toLowerCase(Locale.ROOT),
                        "content", message.getText() == null
                                ? ""
                                : message.getText()
                ))
                .toList();
       return  ChatHistoryDto.builder().messages(history).build();

    }
}
