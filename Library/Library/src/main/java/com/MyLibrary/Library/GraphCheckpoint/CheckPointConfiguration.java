package com.MyLibrary.Library.GraphCheckpoint;

import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.checkpoint.PostgresSaverV2;
import org.bsc.langgraph4j.spring.ai.serializer.jackson.SpringAIJacksonStateSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

@Configuration
public class CheckPointConfiguration {
    @Bean
    public PostgresSaverV2 postgresSaverV2(SpringAIJacksonStateSerializer<GraphAgentState> serializer, DataSource dataSource) throws Exception {
        return PostgresSaverV2.builder()
                .stateSerializer(serializer)
                .datasource(dataSource)
                .createTables(true)
                .build();
    }

}
