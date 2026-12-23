package com.MyLibrary.Library.RagPipeline.ChatClientConfig;

import com.MyLibrary.Library.RagPipeline.RagTools.RagTools;
import com.MyLibrary.Library.RagPipeline.RagUtils.RagUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientRag {
    @Bean
    public ChatClient ragChatClientR(ChatClient.Builder builder){
        return builder.build();
    }
    @Bean
    public ChatClient mainAgentChatClient(ChatClient.Builder builder, RagTools ragTools){
             return builder
                     .defaultTools(ragTools)
                     .build();
    }
    @Bean
    public ChatClient selfQueryChatClient(ChatClient.Builder builder){
         return builder.build();

    }
    @Bean
    public ChatClient generationNode(ChatClient.Builder builder){
        return builder.build();
    }
}
