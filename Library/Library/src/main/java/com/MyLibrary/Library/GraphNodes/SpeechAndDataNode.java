package com.MyLibrary.Library.GraphNodes;

import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Map;

@Component
public class SpeechAndDataNode implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;
    private TextToSpeechModel textToSpeechModel;
    private Resource resource;
    SpeechAndDataNode(@Qualifier("textToSpeechClient") ChatClient chatClient, TextToSpeechModel textToSpeechModel, @Value("classpath:Document/TextToSpeech.txt") Resource resource){
       this.chatClient=chatClient;
       this.resource=resource;
       this.textToSpeechModel=textToSpeechModel;
    }

    @Override
    public Map<String, Object> apply(GraphAgentState state) throws Exception {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(resource);
        Message systemMessage =  systemPromptTemplate.createMessage(Map.of("userQuery",state.getQuery()));

        var content = chatClient.prompt(state.getLastMessage().getText()).system(systemMessage.getText()).call().content();
        TextToSpeechPrompt textToSpeechPrompt= new TextToSpeechPrompt(content);
        TextToSpeechResponse response = textToSpeechModel.call(textToSpeechPrompt);
        byte[] audioBytes = response.getResult().getOutput();
        String audioBase64 = Base64.getEncoder().encodeToString(audioBytes);
        return Map.of(GraphAgentState.LLM_SPEECH_RES, audioBase64);
    }

}
