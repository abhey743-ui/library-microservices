package com.DataIngestion.VectorStore;

import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.opensearch.OpenSearchVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
public class VectorStoreConfig {
    @Bean
    public OpenSearchClient openSearchClient() {
        HttpHost host = new HttpHost("http",
                System.getenv().getOrDefault("OPENSEARCH_HOST", "localhost"), 9200);
        var transport = ApacheHttpClient5TransportBuilder.builder(host).build();
        return new OpenSearchClient(transport);
    }
    @Bean
    public VectorStore openSearchVectorStore(
            OpenSearchClient openSearchClient,
            EmbeddingModel embeddingModel) {

        return OpenSearchVectorStore.builder(
                        openSearchClient,
                        embeddingModel)
                .index("university-library-documents")
                .dimensions(1536)
                .initializeSchema(true)
                .similarityFunction("cosinesimil")
                .useApproximateKnn(true)
                .build();
    }
    @Bean
    public VectorStore openSearchVectorStoreCsv(
            OpenSearchClient openSearchClient,
            EmbeddingModel embeddingModel) {

        return OpenSearchVectorStore.builder(
                        openSearchClient,
                        embeddingModel)
                .index("university-books")
                .dimensions(1536)
                .initializeSchema(true)
                .similarityFunction("cosinesimil")
                .useApproximateKnn(true)
                .build();
    }
}
