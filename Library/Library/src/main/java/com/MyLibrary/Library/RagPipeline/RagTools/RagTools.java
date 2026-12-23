
package com.MyLibrary.Library.RagPipeline.RagTools;

import com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling.OpenSearchCusException;
import com.MyLibrary.Library.RagPipeline.MongoDB.ParentDocument;
import com.MyLibrary.Library.RagPipeline.MongoDB.ParentDocumentRepository;
import com.MyLibrary.Library.RagPipeline.RagUtils.RagUtils;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.OpenSearchException;
import org.opensearch.client.opensearch._types.query_dsl.HybridQuery;
import org.opensearch.client.opensearch._types.query_dsl.KnnQuery;
import org.opensearch.client.opensearch._types.query_dsl.MatchQuery;
import org.opensearch.client.opensearch._types.query_dsl.Query;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
import org.jetbrains.annotations.NotNull;
import java.io.IOException;
import java.util.*;
import static reactor.netty.http.HttpConnectionLiveness.log;

@Component
public class RagTools {

    private ChatClient chatClient;

    private RestClient restClient;
    private VectorStore csvBookVectorStore;
    private ObjectMapper objectMapper;

    @Value("${tav.api-key}")
    private String API_KEY;
    private EmbeddingModel embeddingModel;
    private OpenSearchClient openSearchClient;
    private ParentDocumentRepository parentDocumentRepository;
    private RagUtils ragUtils;
    RagTools(ObjectMapper objectMapper,@Qualifier("selfQueryChatClient") ChatClient chatClient, VectorStore vectorStore, RagUtils ragUtils, ParentDocumentRepository parentDocumentRepository, OpenSearchClient openSearchClient, EmbeddingModel embeddingModel) {
        this.csvBookVectorStore=vectorStore;
        this.objectMapper=objectMapper;
        this.restClient = RestClient.builder()

                .baseUrl("https://api.tavily.com")
                .build();
        this.embeddingModel = embeddingModel;
        this.ragUtils = ragUtils;
        this.parentDocumentRepository = parentDocumentRepository;
        this.openSearchClient = openSearchClient;
    }

    @Tool(description = "Search the public internet for generic information, publicly available resources, current topics, articles and documentation. Use this tool for general online information rather than information stored in the internal university library knowledge base.")
    public StringBuilder FetchDataOnline(@ToolParam(description = "This is the query") String query) {
         log.info("Entered the the web search tool");
         log.info("The LLM Generated web search query is  query is {}",query);
        ObjectNode objectNode = JsonNodeFactory.instance.objectNode();
        objectNode.put("query", query);
        objectNode.put("search_depth", "advanced");
        objectNode.put("max_results", 5);

        ObjectNode data = restClient.post()
                .uri("/search")
                .header("Authorization", "Bearer " + API_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .body(objectNode)
                .retrieve()
                .body(ObjectNode.class);

        JsonNode results = data.path("results");
        StringBuilder stringBuilder = new StringBuilder();

        for (JsonNode r : results) {
            String title = r.path("title").asString();
            String url = r.path("url").asString();
            String content = r.path("raw_content").asString();

            stringBuilder.append("Title : " + title + "/n");
            stringBuilder.append("URL : " + url + "/n");
            stringBuilder.append("CONTENT : " + content);
            stringBuilder.append("/n/n");
        }
        log.info("The final web Searched result is {}", stringBuilder);
        return stringBuilder;
    }

    @Tool(description = "Search the internal university library knowledge base using hybrid retrieval. This tool processes multiple search queries individually, performs keyword and vector retrieval, retrieves the corresponding parent documents from MongoDB, combines the ranked results using Reciprocal Rank Fusion, and performs final reranking against the original user query.")
    public List<Document> performHybridSearch(

            @ToolParam(description = "This is the original user query") String query,
            @ToolParam(description = "This is the reranking values, how many parent documents are fine") int topKReranking,
            @ToolParam(description = "Multiple search queries for individual hybrid retrieval") List<String> queries,
            @ToolParam(description = "Number of nearest vector candidates") int TopNVectorSearch,
            @ToolParam(description = "Size of the hybrid search results") int sizeOfTheResult
    ) throws IOException, OpenSearchCusException {
        List<List<Document>> mainDoc = new ArrayList<>();
        for (String q : queries) {
            log.info("Just entered the Rag hybrid Search");
            log.info("The user queries are  {}",queries);

            float[] em = embeddingModel.embed(q);

            log.info("The generated query vector is {}", em);

            List<Float> vectorList = new ArrayList<>(em.length);

            for (float v : em) {
                vectorList.add(v);
            }

            Query query1 = MatchQuery.of(m -> m
                    .field("content")
                    .query(FieldValue.of(q))
            ).toQuery();

            org.opensearch.client.opensearch._types.query_dsl.Query vectorQuery = KnnQuery.of(k -> k
                    .field("embedding")
                    .vector(vectorList)
                    .k(TopNVectorSearch)
            ).toQuery();

            org.opensearch.client.opensearch._types.query_dsl.Query hybridQuery = HybridQuery.of(h -> h
                    .queries(List.of(query1, vectorQuery))
            ).toQuery();

            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index("university-library-documents")
                    .pipeline("hybrid-search-pipeline")
                    .query(hybridQuery)
                    .size(sizeOfTheResult)
            );
            SearchResponse<Map<String, Object>> response;

            try {
                response = openSearchClient.search(
                        searchRequest,
                        (Class<Map<String, Object>>) (Class<?>) Map.class
                );
            } catch (IOException ex) {
                   throw new IOException("Please try again ");
            }catch (OpenSearchException ex){
                   throw new OpenSearchCusException("Please try again");
            }

            List<Document> docs = response.hits()
                    .hits()
                    .stream()
                    .map(m -> {
                        Map<String, Object> source = m.source();

                        String content = source != null && source.get("content") != null
                                ? source.get("content").toString()
                                : "";
                        @SuppressWarnings("unchecked")
                        Map<String, Object> metadata = source != null && source.get("metadata") instanceof Map<?, ?> map
                                ? (Map<String, Object>) map
                                : Map.of();

                        return new Document(m.id(), content, metadata);
                    })
                    .toList();

            List<Document> queryParentDocs = new ArrayList<>();
            HashSet<String> pSet = new HashSet<>();

            for (Document d : docs) {
                String parentId = d.getMetadata().get("parent_id").toString();

                if (pSet.contains(parentId)) {
                    continue;
                }

                Optional<ParentDocument> parentDocument = parentDocumentRepository.findById(parentId);

                Document pDoc = new Document(
                        parentDocument.get().getId(),
                        parentDocument.get().getContent(),
                        parentDocument.get().getMetadata()
                );

                queryParentDocs.add(pDoc);
                pSet.add(parentId);
            }

            mainDoc.add(queryParentDocs);
        }
         List<Document>rankFusedDocs= ragUtils.rankFusion(mainDoc);

         List<Document> r = ragUtils.Reranking(query,rankFusedDocs, topKReranking);
         return r;
    }
    @Tool(description = """
        Search the book collection for relevant book details.
        Apply the supplied metadata filters to restrict the search results.
        Use semantic similarity to find relevant books within the filtered results.
        Return a maximum of 5 relevant books.
        Do not use this tool to retrieve the entire book collection.
        """)
    public List<Document> fetchBookData(

            @ToolParam(description = """
                Metadata filters used to narrow down books.
                Provide metadata key-value pairs matching the stored document metadata.
                All supplied filters are combined using AND.
                """)
            Map<String, String> metadataFilters,

            @ToolParam(description = """
                Natural-language search query describing the book details or content being requested.
                """)
            String query
    )
    {
        String fields = """
                catalogue_record_id,local_test_identifier,
                title,subtitle,author,additional_contributors,
                publication_year,edition,publisher,category,
                subcategory,subject_headings,keywords,language,reading_level,
                intended_audience,format,page_count,series,description,chapter_outline
                ,branch,collection_area,call_number,total_copies,available_copies
                ,catalogue_status,loan_eligibility,related_subjects,search_text
                ,data_provenance
                """;

        String  filter = chatClient.prompt()
                .system("Convert the user's request into a valid Spring AI vector store" +
                        " metadata filter expression. Only use the provided metadata fields: " +fields )
                .user(query)
                .call()
                .content();
        org.springframework.ai.vectorstore.SearchRequest searchRequest =org.springframework
                .ai.vectorstore.SearchRequest.builder()
                .query(query)
                .topK(5)
                .filterExpression(filter)
                .build();
        return csvBookVectorStore.similaritySearch(searchRequest);
    }
    @Tool(description = """
        Performs OpenSearch k-NN retrieval followed by Maximal Marginal Relevance (MMR) reranking.
        Use this tool when the user needs diverse, relevant documents with minimal redundant information.
        MMR balances query relevance and document diversity to provide a varied set of results.
        For regular semantic retrieval where diversity is not required, use the standard semantic search tool.
        """)
    public List<Document> mmrKnn(

            @ToolParam(description = "The user's search query used to retrieve relevant documents.")
            String query,
            @ToolParam(description = "The number of initial candidate documents to retrieve from OpenSearch before applying MMR.")
            int fetch_top,
            @ToolParam(description = "The number of final diversified documents to return after MMR reranking.")
            int tok_k,
            @ToolParam(description = "The relevance-diversity balancing parameter between 0.0 and 1.0. Higher values prioritize query relevance, while lower values prioritize diversity and reduce redundant results.")
            Double lamFunc
    ) throws IOException {
        float[] embF = embeddingModel.embed(query);

        List<Float> finalEmb = new ArrayList<>(embF.length);

        for (float f : embF) {
            finalEmb.add(f);
        }
        Query knnK = KnnQuery.of(q -> q
                .k(fetch_top)
                .vector(finalEmb)
                .field("embedding")
        ).toQuery();

        SearchRequest src = SearchRequest.of(s ->
                s.query(knnK)
                        .index("university-library-documents")
                        .size(fetch_top)
        );

        SearchResponse<JsonNode> nNod =
                openSearchClient.search(src, JsonNode.class);

        List<Hit<JsonNode>> ansLis = nNod.hits().hits();

        List<Document> selectedDocs = new ArrayList<>();
        List<Document> unselectedDoc = new ArrayList<>();

        for (int i = 0; i < ansLis.size(); i++) {

            Hit<JsonNode> ele = ansLis.get(i);
            JsonNode source = ele.source();

            Document finalDoc = objectMapper.treeToValue(
                    source, Document.class
            );

            finalDoc = finalDoc.mutate()
                    .score(ele.score())
                    .build();

            if (i == 0) {
                selectedDocs.add(finalDoc);
            } else {
                unselectedDoc.add(finalDoc);
            }
        }
        while (selectedDocs.size() < tok_k && !unselectedDoc.isEmpty()) {

            Document bestDocument = null;
            Double bestMmrScore = Double.NEGATIVE_INFINITY;

            for (Document dc : unselectedDoc) {

                Double maxSim = 0.0;

                for (Document s : selectedDocs) {

                    Double tempScore = getSimilarity(dc, s);

                    if (tempScore > maxSim) {
                        maxSim = tempScore;
                    }
                }
                Double relevance = dc.getScore();

                Double finalMmrScore =
                        (lamFunc * relevance)
                                - ((1.0 - lamFunc) * maxSim);

                if (finalMmrScore > bestMmrScore) {
                    bestMmrScore = finalMmrScore;
                    bestDocument = dc;
                }
            }
            if (bestDocument == null) {
                break;
            }

            selectedDocs.add(bestDocument);
            unselectedDoc.remove(bestDocument);
        }

        return selectedDocs;
    }

    private Double getSimilarity(Document d1, Document d2) {

        float[] emb1 = embeddingModel.embed(d1.getText());
        float[] emb2 = embeddingModel.embed(d2.getText());

        if (emb1.length != emb2.length) {
            throw new IllegalArgumentException("Embedding dimensions do not match");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < emb1.length; i++) {
            dotProduct += emb1[i] * emb2[i];
            normA += emb1[i] * emb1[i];
            normB += emb2[i] * emb2[i];
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        double cosine = dotProduct /
                (Math.sqrt(normA) * Math.sqrt(normB));

        return (cosine + 1.0) / 2.0;
    }
}
