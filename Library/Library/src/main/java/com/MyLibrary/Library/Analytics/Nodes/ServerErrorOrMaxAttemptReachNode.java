package com.MyLibrary.Library.Analytics.Nodes;
import com.MyLibrary.Library.GraphState.GraphAgentState;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ServerErrorOrMaxAttemptReachNode implements NodeAction<GraphAgentState> {
    private ChatClient chatClient;

    ServerErrorOrMaxAttemptReachNode(@Qualifier("CubeQueryChatClient") ChatClient chatClient){
            this.chatClient=chatClient;
    }

    @Override
    public Map<String, Object> apply(GraphAgentState state) throws Exception {
         String  iSServerErr = GraphAgentState.ERROR_TYPE;

         String  result;
         if(iSServerErr !=null && iSServerErr.equals("SERVER_ERROR")){
             String userMess = "The error message was :" + GraphAgentState.ERROR_MESSAGE;
             result = chatClient.prompt()
                     .user(userMess).
                     system("Well there was a server error please fine the error and display the " +
                     "relevant content for the user and make sure do not expose the external details please").call().content();
         }
         String sysMess= "The bot has reached max attempts for writing the the cube query the query was :"+
                 GraphAgentState.CUBE_QUERY + "Please write a friendly request to the user regarding this do not " +
                 "expose the internal details please ";
        String data =  chatClient.prompt().system(sysMess).call().content();

        AssistantMessage assistantMessage=AssistantMessage.builder().content(data)
                .build();
        return Map.of(GraphAgentState.USER_MESSAGES,assistantMessage);
    }
}
