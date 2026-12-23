package com.MyLibrary.Library.RagPipeline.RagNodes;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMCallException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMEmptyResponseException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMRequestRejectedException;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
public class GenerationNodeRag implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;

    GenerationNodeRag(@Qualifier(value = "generationNode") ChatClient chatClient){
           this.chatClient=chatClient;
    }
    @Override
    public Map<String, Object> apply(GraphAgentState state) throws Exception {
        var result = "";

        if(state.getRagQuestionType().equals("fetch")) {
            result = chatClient.prompt(state.getQuery().get())
                    .system("Please answer the question professionally").call().content();
        }else{
            String promptU = "The query is : "+ state.getQuery().get()
                    +" And the LLM response was :" +
                    " "+ state.getIntermediateRagResponse();
            try {
                result = chatClient.
                        prompt(promptU)
                        .system("Please professionally" +
                                " read the query and the response" +
                                " and please do not change" +
                                " the details only make this " +
                                "response professional fuller," +
                                " natural in tone and easy to" +
                                " understand" +
                                "do not ever add the commands I m giving you such as give writing with answer \" here is  processional answer \" please I\n" +
                                "   request. Your duty is to deliver the answer based on the question naturally do not repeat\n" +
                                "   the commands i m giving uou please.")
                        .call()
                        .content();

            }catch (TransientAiException e ) {
                throw new LLMCallException("Please try again later");

            }catch(NonTransientAiException e){
                throw new LLMRequestRejectedException("The request rejected ");
            }

            if(result.isBlank()&&result.isEmpty()){
                throw new LLMEmptyResponseException("Please try again later");
            }
        }
        assert result != null;
        AssistantMessage assistantMessage= new AssistantMessage(result);
        return Map.of(GraphAgentState.USER_MESSAGES,assistantMessage);

    }
}
