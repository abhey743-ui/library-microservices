package com.MyLibrary.Library.ToolIndexConfig;
import org.springframework.ai.tool.toolsearch.ToolIndex;
import org.springframework.ai.tool.toolsearch.index.vectorstore.VectorToolIndex;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorToolIndexConfig {

    @Bean
    public ToolIndex toolIndex(@Qualifier("toolVectorStore") VectorStore vectorStore){
          return new VectorToolIndex(vectorStore);
    }

}
