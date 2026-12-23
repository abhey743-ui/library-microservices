package com.MyLibrary.Library.Analytics.Nodes;

import com.MyLibrary.Library.Analytics.Dto.CubeQueryPlan;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
public class RegenerationOfQueryNode implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;
    private Resource resource;
    RegenerationOfQueryNode(@Value("classpath:Document/RegenerateQueryPlan.txt") Resource resource, @Qualifier("CubeQueryChatClient") ChatClient chatClient){
        this.chatClient=chatClient;
        this.resource =resource;
    }
    @Override
    public Map<String, Object> apply(GraphAgentState graphAgentState) throws Exception {
        SystemPromptTemplate systemPromptTemplate=new SystemPromptTemplate(resource);
        Message message = systemPromptTemplate.createMessage();
        CubeQueryPlan cubeQueryPlan= chatClient.prompt(graphAgentState.getQuery().get())
                .system(message.getText())
                .call().entity(CubeQueryPlan.class);

        if(cubeQueryPlan.whyNotQueryPossible()==null){
            return Map.of(GraphAgentState.CUBE_QUERY,cubeQueryPlan,GraphAgentState.IS_QUERY_POSSIBLE
                    ,cubeQueryPlan.isQueryPossible()
            );


        }
        AssistantMessage assistantMessage = AssistantMessage.builder().content(cubeQueryPlan.whyNotQueryPossible()).build();
        return Map.of(GraphAgentState.CUBE_QUERY,cubeQueryPlan,GraphAgentState.IS_QUERY_POSSIBLE
                ,cubeQueryPlan.isQueryPossible(),GraphAgentState.WHY_NOT_QUERY_POSSIBLE,cubeQueryPlan.whyNotQueryPossible()
                ,GraphAgentState.USER_MESSAGES,assistantMessage
        );
    }
}
