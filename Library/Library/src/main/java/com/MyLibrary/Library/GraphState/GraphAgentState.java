package com.MyLibrary.Library.GraphState;
import com.MyLibrary.Library.Analytics.Dto.CubeQueryPlan;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;
import org.springframework.ai.audio.tts.Speech;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Component
public class GraphAgentState extends AgentState {
    public static String USER_MESSAGES= "userMessages";
    public  static  String IS_IT_ANALYTICS_QUERY =  "isItAnalyticsQuery";


    public static  String IS_IT_NORMAL_RAG_QUERY = "isItNormalRagQuery";

    public  static String  IS_IT_NORMAL_TOOL_CALLING_QUERY= "isItNormalToolCallingQuery";


    public static String CONTEXT="context";
    public static String IS_ONLY_NORMAL_RAG_QUERY = "isOnlyNormalRagQuery";
    public static String THREAD_ID="threadId";
    public static String QUERY ="query";
    public static String CUBE_QUERY ="cube_query";
    public static final String QUERY_RESULT  = "queryResult";
    public static final String ATTEMPTS      = "attempts";
    public static final String MAX_ATTEMPTS  = "maxAttempts";
    public static final String ERROR_TYPE    = "errorType";
    public static final String ERROR_MESSAGE = "errorMessage";
    public static final String FINAL_MESSAGE = "finalMessage";
    public static final String  IS_QUERY_POSSIBLE ="isQueryPossible";
    public static final String WHY_NOT_QUERY_POSSIBLE ="whyNotQueryPossible";
    public static final String INTERMEDIATE_RAG_RESPONSE= "intermediate_rag_response";
    public  static final String RAG_QUESTION_TYPE="ragQuestionType";

    public static String SPEECH="speech";
    public  static String IS_SPEECH_COM ="isSpeechCom";
    public static String LLM_SPEECH_CONVERSION="llmSpeechConversion";
    public static String LLM_SPEECH_RES="llmSpeechRes";


    public static final Map<String, Channel<?>> SCHEMA = Map.<String, Channel<?>>ofEntries(
            Map.entry(USER_MESSAGES, Channels.appenderWithDuplicate(ArrayList::new)),
            Map.entry(CONTEXT,                  Channels.base((o, n) -> n)),
            Map.entry(IS_ONLY_NORMAL_RAG_QUERY, Channels.base((o, n) -> n)),
            Map.entry(QUERY,                    Channels.base((o, n) -> n)),
            Map.entry(THREAD_ID,                Channels.base((o, n) -> n)),
            Map.entry(CUBE_QUERY,               Channels.base((o, n) -> n)),
            Map.entry(QUERY_RESULT,             Channels.base((o, n) -> n)),
            Map.entry(ATTEMPTS,                 Channels.base((o, n) -> n)),
            Map.entry(MAX_ATTEMPTS,             Channels.base((o, n) -> n)),
            Map.entry(ERROR_MESSAGE,            Channels.base((o, n) -> n)),
            Map.entry(ERROR_TYPE,               Channels.base((o, n) -> n)),
            Map.entry(FINAL_MESSAGE,            Channels.base((o, n) -> n)),
            Map.entry(IS_IT_ANALYTICS_QUERY,            Channels.base((o, n) -> n)),
            Map.entry(IS_IT_NORMAL_RAG_QUERY,            Channels.base((o, n) -> n)),
            Map.entry(IS_IT_NORMAL_TOOL_CALLING_QUERY,            Channels.base((o, n) -> n)),
            Map.entry(IS_QUERY_POSSIBLE,            Channels.base((o, n) -> n)),
            Map.entry(WHY_NOT_QUERY_POSSIBLE,            Channels.base((o, n) -> n)),


            Map.entry(LLM_SPEECH_CONVERSION,            Channels.base((o, n) -> n)),
            Map.entry(LLM_SPEECH_RES,            Channels.base((o, n) -> n)),
            Map.entry(IS_SPEECH_COM,            Channels.base((o, n) -> n)),
            Map.entry(SPEECH,            Channels.base((o, n) -> n)),
            Map.entry(RAG_QUESTION_TYPE,            Channels.base((o, n) -> n)),
            Map.entry(INTERMEDIATE_RAG_RESPONSE,            Channels.base((o, n) -> n))
    );

    public Optional<CubeQueryPlan> getCubeQuery(){
           return value(CUBE_QUERY);
    }
    public Optional<String>getQueryResult(){
            return value(QUERY_RESULT);
    }

    public GraphAgentState(Map<String, Object> initData) {
        super(initData);
    }
    public Optional<List<Message>> getAllMessage(){
              return this.<List<Message>>value(USER_MESSAGES);
    }
    public Optional<Object> getContext(){
          return value(CONTEXT);
    }
    public Optional<Boolean> getIsOnlyNormalRagQuery(){
           return this.<Boolean>value(IS_ONLY_NORMAL_RAG_QUERY);
    }
    public Optional<String>getQuery(){
         return value(QUERY);
    }
    public Message getLastMessage(){
         List<Message> lis = getAllMessage().get();
        return lis.get(lis.size()-1);
    }
    public int attempts()      {
        return this.<Integer>value(ATTEMPTS).orElse(0);
    }
    public int maxAttempts()   { return this.<Integer>value(MAX_ATTEMPTS).orElse(3); }
    public String errorType()  {


            return this.<String>value(ERROR_TYPE).orElse("NONE");

    }
    public Optional<String> errorMessage() { return value(ERROR_MESSAGE); }
    public Optional<String> getThreadId(){
         return value(THREAD_ID);
    }



    public Optional<Boolean> getIsItNormalRagQuery(){
         return value(IS_IT_NORMAL_RAG_QUERY);
    }


    public Optional<Boolean> getIsItNormalToolCalling(){
          return value(IS_IT_NORMAL_TOOL_CALLING_QUERY);
    }
    public Optional<Boolean> isItAnalyticalQuery(){
         return value(IS_IT_ANALYTICS_QUERY);
    }
    public Optional<Boolean>isQueryPossible(){
           return value(IS_QUERY_POSSIBLE);
    }

    public Optional<String>whyNotQueryPossible(){
          return value(WHY_NOT_QUERY_POSSIBLE);
    }
    public Optional<String> getSpeech() {
        return this.<String>value(SPEECH);
    }
    public Optional<String>getSpeechConversion(){
          return value(LLM_SPEECH_CONVERSION);
    }
    public Optional<String>getIsSpeechCom(){
         return value(IS_SPEECH_COM);
    }
    public Optional<String>getLlmSpeechRes(){
          return value(LLM_SPEECH_RES);
    }
    public Optional<String> getRagQuestionType(){
         return value(RAG_QUESTION_TYPE);
    }
    public Optional<String> getIntermediateRagResponse(){
          return value(INTERMEDIATE_RAG_RESPONSE);

    }

}
