package com.MyLibrary.Library.Analytics.CubeContClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CubeChatClientConfig {

    @Bean
    public ChatClient CubeQueryChatClient(ChatClient.Builder builder){
           return builder
                   .defaultOptions(ChatOptions.builder().temperature(0.1))
                   .build();

    }

    @Configuration
    public class JacksonConfig {
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }
}
