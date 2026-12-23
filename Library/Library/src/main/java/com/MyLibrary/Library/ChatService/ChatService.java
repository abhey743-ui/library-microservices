package com.MyLibrary.Library.ChatService;

import com.MyLibrary.Library.Dto.LlmResponseDto;
import com.MyLibrary.Library.Dto.SimpleChatDto;
import com.MyLibrary.Library.GraphCompileConfig.GraphConfig;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import lombok.AllArgsConstructor;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.RunnableConfig;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@AllArgsConstructor
public class ChatService {
    CompiledGraph<GraphAgentState>  graphConfig;
    public  SimpleChatDto chat(String query ) throws GraphStateException {

        UserMessage userFirstMessage= UserMessage.builder()
                .text(query).build();

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId("admin")
                .build();
       var inp =  GraphInput.args(Map.of(GraphAgentState.QUERY,query
               ,GraphAgentState.THREAD_ID,"admin"
             ,GraphAgentState.USER_MESSAGES, userFirstMessage
               ,GraphAgentState.IS_SPEECH_COM,"NO")
            );
       var g = graphConfig.invoke(inp,runnableConfig);
       Message lastMessage = g.get().getLastMessage();
       Map<String,String > assistantMessage= new HashMap<>(Map.of("role","assistant","content",lastMessage.getText()));
       return  SimpleChatDto.builder().messageType("assistant").content(lastMessage.getText()).build();


    }
    public LlmResponseDto speechChat(MultipartFile multipartFile) throws IOException {

        String audioBase64 = Base64.getEncoder()
                .encodeToString(multipartFile.getBytes());
        GraphInput graphInput= GraphInput.args(Map.
                   of(GraphAgentState.IS_SPEECH_COM,"YES"
                           ,GraphAgentState.SPEECH,audioBase64));
        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId("admin")
                .build();
          var data  =  graphConfig.invoke(graphInput,runnableConfig);
        String audioFile = data.get().getLlmSpeechRes().get();
        byte[] audioBytes = Base64.getDecoder().decode(audioFile);

            LlmResponseDto llmResponseDto= new LlmResponseDto();
           llmResponseDto.setAudio(audioBytes);
           llmResponseDto.setTextData(data.get().getLastMessage().getText());
           llmResponseDto.setUserQuery(data.get().getQuery().get());
             llmResponseDto.setAudioContentType("audio/mpeg");


             System.out.println("The Audio bye is"+audioBytes);
        System.out.println("The LLM text is "+ data.get().getLastMessage().getText());
        System.out.println("The user query is :" +data.get().getQuery().get());

           return llmResponseDto;
    }

}
