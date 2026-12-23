package com.MyLibrary.Library.SerializerConfiguration;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.spring.ai.serializer.jackson.SpringAIJacksonStateSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SerializerConfig {
    @Bean
    public SpringAIJacksonStateSerializer<GraphAgentState> chatBotStateSerializer() {
        return new SpringAIJacksonStateSerializer<>(GraphAgentState::new);
    }
}
