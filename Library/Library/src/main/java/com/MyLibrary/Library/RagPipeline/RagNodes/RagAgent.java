package com.MyLibrary.Library.RagPipeline.RagNodes;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMCallException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMEmptyResponseException;
import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.LLMRequestRejectedException;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.model.tool.ToolCallLimitBehavior;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;


@Component
@Slf4j
public class RagAgent implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;
    private Resource resource;

   public  RagAgent(BulkheadRegistry bulkheadRegistry,RateLimiterRegistry rateLimiterRegistry, @Qualifier("mainAgentChatClient") ChatClient chatClient, @Value("classpath:document/MainAgent.txt") Resource resource) {
        this.chatClient = chatClient;
        BulkheadConfig bulkheadConfig= BulkheadConfig.custom()
                .maxConcurrentCalls(4)
                .maxWaitDuration(Duration.ZERO).build();
        bulkheadRegistry.bulkhead("agentBulkHead",bulkheadConfig);
        RateLimiterConfig rateLimiterConfig=  RateLimiterConfig.custom().limitForPeriod(10)
                .timeoutDuration(Duration.ZERO)
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .build();
        rateLimiterRegistry.rateLimiter("agentRateLimiter",rateLimiterConfig);
        this.resource=resource;

    }
    @Override
    @RateLimiter(name = "agentRateLimiter")
    @Bulkhead(name = "agentBulkHead")

    public Map<String, Object> apply(GraphAgentState state) throws Exception {
        log.info("The user search query is {}",state.getQuery().get());
        SystemMessage systemMessage= new SystemMessage(resource);
        ToolCallingManager toolCallingManager= ToolCallingManager
                .builder()
                .maxCallsPerTool(3)
                .maxTotalToolCalls(6)
                .onLimitExceeded(ToolCallLimitBehavior.RETURN_ERROR_RESPONSE)
                .build();
        var toolCalling = ToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .build();
        String result ="";
         try {

             result = chatClient.
                     prompt(state.getQuery().get())
                     .advisors(toolCalling)
                     .system(systemMessage.getText())
                     .call().content();

         } catch (TransientAiException e ) {
             throw new LLMCallException("Please try again later");

         }catch(NonTransientAiException e){
             throw new LLMRequestRejectedException("The request rejected ");
         }

        if(result.isBlank()&&result.isEmpty()){
            throw new LLMEmptyResponseException("Please try again later");
        }
        log.info("The query result is {}",result);
         return Map.of(GraphAgentState.INTERMEDIATE_RAG_RESPONSE,result);
    }
}
