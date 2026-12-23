package com.MyLibrary.Library.Analytics.Nodes;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import java.util.Map;



@Component
public class AnalyticsReportGenerationNode implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;
    private Resource resource;
    AnalyticsReportGenerationNode(@Value("classpath:document/Reporting.txt") Resource resource, @Qualifier("CubeQueryChatClient") ChatClient chatClient){
        this.chatClient=chatClient;
        this.resource=resource;
    }

    @Override
    public Map<String, Object> apply(GraphAgentState graphAgentState) throws Exception {
          String  Qr =   graphAgentState.getQueryResult().get();
        SystemPromptTemplate systemPromptTemplate=SystemPromptTemplate.builder()
                .resource(resource)
                .build();
        String userMessage = "The cube query result  is :"+ Qr +" and the query was : "+ graphAgentState.getQuery().get();
        Prompt prompt=new Prompt(systemPromptTemplate.createMessage());

         String  result = chatClient.prompt(prompt).user(userMessage).call().content();
         AssistantMessage assistantMessage = AssistantMessage.builder().content(result).build();

         System.out.println("***************************************************************");
        System.out.println("LLM GAVE : " + assistantMessage.getText());
        System.out.println("***************************************************************");
        return Map.of(GraphAgentState.USER_MESSAGES,assistantMessage);

    }
}
