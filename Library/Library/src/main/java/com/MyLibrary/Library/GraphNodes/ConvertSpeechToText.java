package com.MyLibrary.Library.GraphNodes;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import lombok.AllArgsConstructor;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@AllArgsConstructor
@Component
public class ConvertSpeechToText implements NodeAction<GraphAgentState> {
    OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;
    @Override
    public Map<String, Object> apply(GraphAgentState state) throws Exception {
        String audio = state.getSpeech().get();

        byte[] audioBytes = Base64.getDecoder()
                .decode(audio);

        Resource resource = new ByteArrayResource(audioBytes) {

            @Override
            public String getFilename() {
                return "speech.webm";
            }
        };

        AudioTranscriptionPrompt audioTranscriptionPrompt = new
                AudioTranscriptionPrompt(resource);
        AudioTranscriptionResponse audioTranscriptionResponse = openAiAudioTranscriptionModel.call(audioTranscriptionPrompt);
       String data  =  audioTranscriptionResponse.getResult().getOutput();

       UserMessage userMessage=  new UserMessage(data);
       return Map.of(GraphAgentState.LLM_SPEECH_CONVERSION,data,GraphAgentState.QUERY,data,GraphAgentState.USER_MESSAGES,userMessage);

    }
}
