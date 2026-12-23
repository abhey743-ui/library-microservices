package com.MyLibrary.Library.Analytics.Nodes;
import com.MyLibrary.Library.Analytics.CubeContClient.CubeClient;
import com.MyLibrary.Library.Analytics.CubeContClient.CubeResult;
import com.MyLibrary.Library.Analytics.Dto.CubeQueryPlan;
import com.MyLibrary.Library.Analytics.Exception.CubeQueryException;
import com.MyLibrary.Library.Analytics.Exception.CubeServerException;
import com.MyLibrary.Library.Analytics.RestClient.CubeClientConfig;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bsc.langgraph4j.action.NodeAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Map;


@Component
public class AnalyticNode implements NodeAction<GraphAgentState> {

    private ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(AnalyticNode.class);

    private final CubeClient cubeClient;

    public AnalyticNode(CubeClient cubeClient,ObjectMapper objectMapper) {
        this.cubeClient = cubeClient;
        this.objectMapper=objectMapper;
    }

    @Override
    public Map<String, Object> apply(GraphAgentState graphAgentState) throws Exception {

        Object rawPlan = graphAgentState
                .<Object>value(GraphAgentState.CUBE_QUERY)
                .orElseThrow(() ->
                        new IllegalStateException("No cube query found in state"));

        CubeQueryPlan plan = objectMapper.convertValue(
                rawPlan,
                CubeQueryPlan.class
        );

        try {

            CubeResult result = cubeClient.load(plan);
            log.info("Cube returned {} rows", result.rowCount());
            return Map.of(
                    GraphAgentState.QUERY_RESULT, result.data().toString(),
                    GraphAgentState.ERROR_TYPE, "NONE",
                    GraphAgentState.ERROR_MESSAGE, ""
            );


        } catch (CubeQueryException e) {
            System.out.println("***************************QUERY ERROR*************************");
            int attempts = graphAgentState.attempts() + 1;
            log.warn("Cube rejected query (attempt {}/{}): {}",
                    attempts, graphAgentState.maxAttempts(), e.getMessage());

            System.out.println("The error message is : " + e.getMessage());
            return Map.of(
                    GraphAgentState.ERROR_TYPE, "QUERY_ERROR",
                    GraphAgentState.ERROR_MESSAGE, e.getMessage(),
                    GraphAgentState.ATTEMPTS, attempts
            );

        } catch (CubeServerException e) {
            System.out.println("***************************SERVER ERROR*************************");
            return Map.of(
                    GraphAgentState.ERROR_TYPE, "SERVER_ERROR",
                    GraphAgentState.ERROR_MESSAGE, e.getMessage(),
                    GraphAgentState.FINAL_MESSAGE,
                    "Something went wrong on our side. Please try again later."
            );
        }
    }
}