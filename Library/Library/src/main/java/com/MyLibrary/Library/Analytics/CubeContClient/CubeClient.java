package com.MyLibrary.Library.Analytics.CubeContClient;

import com.MyLibrary.Library.Analytics.Dto.CubeQueryPlan;
import com.MyLibrary.Library.Analytics.Exception.CubeQueryException;
import com.MyLibrary.Library.Analytics.Exception.CubeServerException;
import tools.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CubeClient {

    private static final Logger log = LoggerFactory.getLogger(CubeClient.class);
    private static final int MAX_CONTINUE_WAIT = 10;
    private static final long CONTINUE_WAIT_MS = 1000;
    private static final int DEFAULT_LIMIT = 100;

    private final RestClient rest;
    private final ObjectMapper mapper;

    public CubeClient(@Qualifier("cubeRestClient") RestClient rest, ObjectMapper mapper) {
        this.rest = rest;
        this.mapper = mapper;
    }

    public CubeResult load(CubeQueryPlan plan) {

        Map<String, Object> body = Map
                .of("query", toCubeQuery(plan));

        log.debug("Cube query: {}", body);

        try {
            for (int attempt = 1; attempt <= MAX_CONTINUE_WAIT; attempt++) {


                JsonNode response = rest.post()
                        .uri("/load")
                        .body(body)
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, (req, res) -> {
                            throw classify(res.getStatusCode().value(), readBody(res.getBody()));
                        })
                        .body(JsonNode.class);


                if (response == null) {
                    throw new CubeServerException("Empty response from Cube");
                }
                if ("Continue wait".equals(response.path("error").asText(null))) {
                    log.debug("Cube still computing (poll {}/{})", attempt, MAX_CONTINUE_WAIT);
                    sleep();
                    continue;
                }

                if (response.hasNonNull("error")) {
                    throw classify(200, response.get("error").asText());
                }

                return new CubeResult(response.path("data"));
            }
            throw new CubeServerException("Cube did not finish computing in time");

        } catch (CubeQueryException | CubeServerException e) {
            throw e;
        } catch (ResourceAccessException e) {
            throw new CubeServerException("Cube is unreachable: " + e.getMessage(), e);
        } catch (RestClientResponseException e) {
            throw new CubeServerException("Unexpected Cube response: " + e.getStatusCode(), e);
        }
    }
    private Map<String, Object> toCubeQuery(CubeQueryPlan p) {
        Map<String, Object> q = new LinkedHashMap<>();
        if (p.measures() != null && !p.measures().isEmpty())     q.put("measures", p.measures());
        if (p.dimensions() != null && !p.dimensions().isEmpty()) q.put("dimensions", p.dimensions());
        if (p.filters() != null && !p.filters().isEmpty())       q.put("filters", p.filters());
        if (p.order() != null && !p.order().isEmpty())           q.put("order", p.order());
        q.put("limit", p.limit() != null ? p.limit() : DEFAULT_LIMIT);
        return q;
    }

    private RuntimeException classify(int status, String rawBody) {
        String message = extractMessage(rawBody);

        if (status == 401 || status == 403) {
            return new CubeServerException("Cube auth failed: " + message);
        }
        if (status == 400 || looksLikeQueryProblem(message)) {
            return new CubeQueryException(message);
        }
        return new CubeServerException("Cube error " + status + ": " + message);
    }
    private boolean looksLikeQueryProblem(String msg) {
        String m = msg.toLowerCase();
        return m.contains("not found for path")
                || m.contains("can't find join path")
                || m.contains("cannot be resolved")
                || m.contains("unknown member")
                || m.contains("invalid");
    }

    private String extractMessage(String body) {
        try {
            return mapper.readTree(body).path("error").asText(body);
        } catch (Exception e) {
            return body;
        }
    }

    private String readBody(InputStream in) {
        try {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }
    private void sleep() {
        try {
            Thread.sleep(CONTINUE_WAIT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CubeServerException("Interrupted while waiting for Cube", e);
        }
    }
}