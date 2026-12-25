package com.MyLibrary.Library.VectorStoreConfig;
import org.apache.hc.core5.http.HttpHost;
import org.apache.lucene.index.VectorSimilarityFunction;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.tool.toolsearch.index.vectorstore.VectorToolIndex;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.opensearch.OpenSearchVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
   public class VectorStoreConfiguration {
    @Bean("documentVectorStore")
    @Primary
    public VectorStore documentVectorStore(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel) {

            return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                    .dimensions(1536)
                    .distanceType(
                            PgVectorStore.PgDistanceType.COSINE_DISTANCE
                    )
                    .indexType(
                            PgVectorStore.PgIndexType.HNSW
                    )
                    .schemaName("public")
                    .vectorTableName("vector_store")
                    .initializeSchema(false)
                    .build();
        }
    @Bean("toolVectorStore")
        public VectorStore vectorToolIndex (JdbcTemplate jdbcTemplate,
                                           EmbeddingModel embeddingModel) {
          return   PgVectorStore.builder(jdbcTemplate, embeddingModel)
                    .dimensions(1536)
                    .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                    .indexType(PgVectorStore.PgIndexType.HNSW)
                    .schemaName("public")
                    .vectorTableName("tool_index")
                    .initializeSchema(true)
                    .build();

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
    @Bean
    public OpenSearchClient openSearchClient() {
        HttpHost host = new HttpHost("http",
                System.getenv().getOrDefault("OPENSEARCH_HOST", "localhost"), 9200);
        var transport = ApacheHttpClient5TransportBuilder.builder(host).build();
        return new OpenSearchClient(transport);
    }
}