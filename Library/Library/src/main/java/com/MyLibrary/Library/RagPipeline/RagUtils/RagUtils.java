package com.MyLibrary.Library.RagPipeline.RagUtils;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;


@Component
@Slf4j
public class RagUtils {

    private final String apiKey;
    private final String model;
    private final RestClient restClient;

    RagUtils(@Value("${cohere.api-key}") String apiKey,
              @Value("${cohere.rerank-model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.cohere.com")
                .build();
    }
    public List<Document> Reranking(String query, List<Document> documents,int TOP_N) {
        log.info("The total doc{" +
                "}", documents.size());

        if (documents.size() <= 1) return documents;
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "query", query,
                    "documents", documents.stream().map(Document::getText).toList(),
                    "top_n", Math.min(documents.size(), TOP_N));

            Map<?, ?> res = restClient.post()
                    .uri("/v2/rerank")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            List<Document> result = new ArrayList<>();
            for (Object o : (List<?>) res.get("results")) {
                Map<?, ?> r = (Map<?, ?>) o;
                int index = ((Number) r.get("index")).intValue();
                double score = ((Number) r.get("relevance_score")).doubleValue();
                log.info("rerank doc={} score={}", documents.get(index).getId(), score);
                result.add(documents.get(index));
            }
            log.info("The fetched data{}",result);
            return result;

        } catch (Exception e) {
            log.warn("Cohere rerank failed, falling back to original order", e);
            return documents.subList(0, Math.min(documents.size(), TOP_N));
        }
    }

    @NotNull
    public List<Document> rankFusion(List<List<Document>> documents) {

        int K = 60;
        int L = 5;

        Map<String, Double> map = new HashMap<>();
        Map<String, Document> docs = new HashMap<>();

        for (List<Document> m : documents) {

            for (int i = 0; i < m.size(); i++) {

                String id = m.get(i).getId();

                if (map.containsKey(id)) {

                    Double score = 1.0 / (K + i + 1);

                    map.put(id, score + map.get(id));

                } else {

                    Double score = 1.0 / (K + i + 1);

                    map.put(id, score);

                    docs.put(id, m.get(i));
                }
            }
        }

        return map.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(L)
                .map(m -> docs.get(m.getKey()))
                .toList();
    }

}
