package com.MyLibrary.Library.RagPipeline.RagNodes;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMEmptyResponseException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMRequestRejectedException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.ai.retry.NonTransientAiException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMCallException;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.bsc.langgraph4j.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class QueryDecisionNode  implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;
    private Resource resource;

    QueryDecisionNode(@Value("classpath:document/QueryDecisionPrompt.txt") Resource resource, @Qualifier("ragChatClientR") ChatClient chatClient ){
         this.chatClient=chatClient;
         this.resource=resource;
    }

    @Override
    public Map<String, Object> apply(GraphAgentState state) throws Exception {
        SystemMessage system  = new SystemMessage(resource);
        String systemMessage= system.getText();
        var result ="";


        try {
            result = chatClient.prompt(state.getQuery()

                    .get()).system(systemMessage).call().content();

        } catch (TransientAiException  e ) {
                throw new LLMCallException("Please try again later");


        }catch(NonTransientAiException e){
             throw new LLMRequestRejectedException("The request rejected ");
        }

        if(result.isBlank()&&result.isEmpty()){
               throw new LLMEmptyResponseException("Please try again later");
        }
        return Map.of(GraphAgentState.RAG_QUESTION_TYPE,result);
    }
}
