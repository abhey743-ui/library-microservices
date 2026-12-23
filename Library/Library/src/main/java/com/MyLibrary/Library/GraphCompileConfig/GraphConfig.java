package com.MyLibrary.Library.GraphCompileConfig;
import com.MyLibrary.Library.Analytics.Nodes.*;
import com.MyLibrary.Library.GraphNodes.*;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import com.MyLibrary.Library.RagPipeline.RagNodes.GenerationNodeRag;

import com.MyLibrary.Library.RagPipeline.RagNodes.QueryDecisionNode;
import com.MyLibrary.Library.RagPipeline.RagNodes.RagAgent;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.bsc.langgraph4j.*;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.checkpoint.PostgresSaverV2;
import org.bsc.langgraph4j.otel.OTELWrapCallTraceHook;
import org.bsc.langgraph4j.spring.ai.serializer.jackson.SpringAIJacksonStateSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Map;
import static org.bsc.langgraph4j.GraphDefinition.END;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;

@Configuration
@AllArgsConstructor
public class GraphConfig {
    private SpringAIJacksonStateSerializer<GraphAgentState> serializer;
    private final OpenTelemetry openTelemetry;
    private DecisionNode decisionNode;
    private PostgresSaverV2 postgresSaverV2;
    private ToolNode toolNode;
    private AnalyticNode analyticNode;
    private CubeQueryNode cubeQueryNode;
    private RegenerationOfQueryNode regenerationOfQueryNode;
    private AnalyticsReportGenerationNode analyticsReportGenerationNode;
    private ServerErrorOrMaxAttemptReachNode serverErrorOrMaxAttemptReachNode;
    private SpeechAndDataNode speechAndDataNode;
    private ConvertSpeechToText convertSpeechToText;
    private RagAgent ragAgent;
    private QueryDecisionNode queryDecisionNode;
    private GenerationNodeRag generationNodeRag;

    @Bean
    public CompiledGraph<GraphAgentState> graph() throws GraphStateException {
        StateGraph<GraphAgentState> graph = new StateGraph<GraphAgentState>(GraphAgentState.SCHEMA, serializer);

        OTELWrapCallTraceHook<GraphAgentState> tracingHook =
                new OTELWrapCallTraceHook<>(serializer);

        graph.addWrapCallNodeHook(tracingHook);
        graph.addWrapCallEdgeHook(tracingHook);

        graph.addNode("cubeQuery", AsyncNodeAction.node_async(cubeQueryNode));
        graph.addNode("analyticsNode",AsyncNodeAction.node_async(analyticNode));
        graph.addNode("toolNode",AsyncNodeAction.node_async(toolNode));
        graph.addNode("reQuery",AsyncNodeAction.node_async(regenerationOfQueryNode));
        graph.addNode("reportingNode",AsyncNodeAction.node_async(analyticsReportGenerationNode));
        graph.addNode("decisionNode", AsyncNodeAction.node_async(decisionNode));
        graph.addNode ("serverErrorAndMutiAttempt",AsyncNodeAction.node_async(serverErrorOrMaxAttemptReachNode));
        graph.addNode("speechToTextNode",AsyncNodeAction.node_async(convertSpeechToText));
        graph.addNode("speechAndDataNode",AsyncNodeAction.node_async(speechAndDataNode));
        graph.addNode("ragAgent",AsyncNodeAction.node_async(ragAgent));
        graph.addNode("queryDecisionNode",AsyncNodeAction.node_async(queryDecisionNode));
        graph.addNode("generationNode",AsyncNodeAction.node_async(generationNodeRag));


        graph.addConditionalEdges(GraphDefinition.START,edge_async(s->{
            if (s.getIsSpeechCom().filter("YES"::equals).isPresent()) {
                       return "speechCom";
                   }else{
                       return "textCom";
                   }
                }), Map.of("speechCom","speechToTextNode",
                     "textCom","decisionNode")
        );
        graph.addEdge("speechToTextNode","decisionNode");


        graph.addConditionalEdges("decisionNode",edge_async(s->{
           if(s.getIsItNormalRagQuery().get()){
                   return "normalRagQuery";
           } else if (s.isItAnalyticalQuery().get()) {
                 return "analyticsRagQuery";
           }
           else return "normalToolCalling";
                }), Map.of("normalRagQuery","queryDecisionNode"
                ,"normalToolCalling","toolNode"
                ,"analyticsRagQuery","cubeQuery")
        );
        graph.addConditionalEdges("cubeQuery",edge_async(s->{
                    if(s.isQueryPossible().get()==false){
                        return "notPossible";
                    }
                    else return "possible";

                }), Map.of("notPossible",END
                        ,"possible","analyticsNode"
                       )
        );
        graph.addConditionalEdges("analyticsNode", edge_async(s -> {

            if ("NONE".equals(s.errorType())) {
                return "noError";
            }
            else if ("QUERY_ERROR".equals(s.errorType())) {

                if (s.attempts() >= s.maxAttempts()) {
                    return "GotMax";
                }
                return "queryError";
            }
            else {
                return "serverError";
            }

        }), Map.of(
                "serverError", "serverErrorAndMutiAttempt",
                "queryError", "reQuery",
                "noError", "reportingNode",
                "GotMax", "serverErrorAndMutiAttempt"
        ));

        graph.addConditionalEdges("reportingNode",edge_async(s->{
            if (s.getIsSpeechCom().filter("YES"::equals).isPresent()) {
                        return "requireSpeech";
                    }
                    else{
                        return "NoSpeech";
                    }
                }), Map.of("NoSpeech",END
                        , "requireSpeech","speechAndDataNode"

                )
        );

        graph.addConditionalEdges("reQuery",edge_async(s->{
                    if(s.isQueryPossible().get() == false){
                        return "notPossible";
                    } else return "possible";

                }), Map.of("",END
                        ,"possible","analyticsNode"
                        ,"notPossible",END
                )
        );
        graph.addEdge("serverErrorAndMutiAttempt",END);

        graph.addConditionalEdges("generationNode",edge_async(s->{
            if (s.getIsSpeechCom().filter("YES"::equals).isPresent()) {
                       return "requireSpeech";
                   }
                   else{
                       return "NoSpeech";
                   }
                }), Map.of("NoSpeech",END
                , "requireSpeech","speechAndDataNode"

                )
        );
        graph.addEdge("queryDecisionNode","ragAgent");
        graph.addEdge("ragAgent","generationNode");



        graph.addConditionalEdges("toolNode",edge_async(s->{
            if (s.getIsSpeechCom().filter("YES"::equals).isPresent()) {
                        return "requireSpeech";
                    }
                    else{
                        return "NoSpeech";
                    }
                }), Map.of("NoSpeech",END
                        , "requireSpeech","speechAndDataNode"

                )
        );
        graph.addEdge("speechAndDataNode",END);
        return graph.compile(CompileConfig.builder()
                        .checkpointSaver(postgresSaverV2)
                      .releaseThread(false)
                .build());
    }
    @PostConstruct
    public void registerOpenTelemetry() {
        GlobalOpenTelemetry.set(openTelemetry);
    }
}
