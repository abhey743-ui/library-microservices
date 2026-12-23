package com.MyLibrary.Library.ChatClientConfiguration;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.tool.toolsearch.ToolIndex;
import org.springframework.ai.tool.toolsearch.index.vectorstore.VectorToolIndex;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfiguration {

    @Bean
    public ChatClient decisionChatClient(ChatClient.Builder builder){
         return builder
                 .defaultOptions(ChatOptions.builder().temperature(0.1))
                 .build();
    }
    @Bean
    public ChatClient ragChatClient(ChatClient.Builder builder){
          return builder
                  .defaultOptions(ChatOptions.builder().temperature(0.1))
                  .build();

    }
    @Bean("ToolCallChatClient")
    public ChatClient toolCallChatClient(ChatClient.Builder builder,
                                         @Qualifier("toolIndex") ToolIndex toolIndex) {

        var advisor = ToolSearchToolCallingAdvisor.builder()
                .toolIndex(toolIndex)
                .maxResults(5)
                .build();
        return builder.defaultOptions(ChatOptions.builder().temperature(0.1))
                .defaultAdvisors(advisor)
                .build();
    }
    @Bean
    public ChatClient textToSpeechClient(ChatClient.Builder builder){
        return builder.build();

    }
}
