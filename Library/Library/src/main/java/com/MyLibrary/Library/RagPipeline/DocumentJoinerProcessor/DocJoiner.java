package com.MyLibrary.Library.RagPipeline.DocumentJoinerProcessor;

import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.join.DocumentJoiner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DocJoiner implements DocumentJoiner {
    @NotNull
    @Override
    public List<Document> join(Map<Query, List<List<Document>>> documentsForQuery) {
          int K =60;
          int L=5;

           Collection<List<List<Document>>> values = documentsForQuery.values();
           Map<String,Double> map = new HashMap<>();
           Map<String,Document>docs= new HashMap<>();
           for(List<List<Document>> d: values){
                for(List <Document> m : d){
                    for(int i=0;i< m.size();i++){
                          String id= m.get(i).getId();
                          if(map.containsKey(id)){
                                  Double score = 1.0 / (K + i);
                                  map.put(id,score+ map.get(id));
                          }else{
                              Double score= 1.0 / (K + i);
                               map.put(id,score);
                               docs.put(id,m.get(i));
                          }
                    }
                }
           }

          return map.entrySet().stream()
                   .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                   .limit(L)
                   .map(m-> docs.get(m.getKey()))
                   .toList();
    }
}
