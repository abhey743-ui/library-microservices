package com.MyLibrary.Library.GraphNodes;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;


@Component
public class ToolNode implements NodeAction<GraphAgentState> {
   private Resource resource;
    private ChatClient chatClient;
    ToolNode(@Qualifier("ToolCallChatClient") ChatClient chatClient,@Value("classpath:Document/Tools.txt") Resource resource){
        this.chatClient=chatClient;
        this.resource=resource;
    }
    @Override
    public Map<String, Object> apply(GraphAgentState graphAgentState) throws Exception {
                    List<Message> lisMes = graphAgentState.getAllMessage().get();
        Prompt prompt = Prompt.builder().messages(lisMes).build();
        SystemPromptTemplate systemPromptTemplate=new SystemPromptTemplate(resource);
        Message systemMessage = systemPromptTemplate.createMessage();
                var data = chatClient.prompt(prompt)
                        .system(systemMessage.getText())
                        .user(GraphAgentState.QUERY).advisors(a -> a.param(ChatMemory.CONVERSATION_ID,GraphAgentState.THREAD_ID )).call().content();
        AssistantMessage assistantMessage= new AssistantMessage(data);
                return Map.of(GraphAgentState.USER_MESSAGES,assistantMessage);
    }

}
