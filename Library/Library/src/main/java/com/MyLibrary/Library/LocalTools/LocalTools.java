//package com.MyLibrary.Library.LocalTools;
//import lombok.AllArgsConstructor;
//import org.springframework.ai.document.Document;
//import org.springframework.ai.mcp.annotation.McpTool;
//import org.springframework.ai.mcp.annotation.McpToolParam;
//import org.springframework.ai.tool.annotation.Tool;
//import org.springframework.ai.tool.annotation.ToolParam;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.stereotype.Component;
//import java.util.List;
//import java.util.stream.Collectors;
//
//
//@Component
//@AllArgsConstructor
//public class LocalTools {
//
//    private VectorStore vectorStore;
//
//    @Tool(
//    name = "RagTool",
//    description = """
//    Retrieves relevant information from the library's vector database using semantic search.
//
//    Use this tool whenever the user's request requires information about library policies, rules, guidelines, procedures, regulations, or other knowledge stored in the library's documents.
//
//    It can also be used alongside other library tools whenever policy or document-based information is needed to interpret, validate, or explain an operation.
//
//    Supported use cases include:
//    - Retrieving library rules and policies.
//    - Checking borrowing, booking, and returning policies.
//    - Finding fine rules, payment policies, and penalty guidelines.
//    - Retrieving membership rules and library procedures.
//    - Answering questions based on library documentation.
//    - Providing policy context before or after executing other library operations.
//
//    Required input: A clear natural-language query describing the information to retrieve.
//
//    Formulate the query based on the user's actual request. Use relevant context from the conversation to make the search more accurate.
//
//    Use the retrieved information as the source of truth for library-specific policies and procedures. Do not invent policies or present unsupported information as official library rules.
//
//    If no relevant information is found, clearly communicate that the requested information could not be located in the available library documents.
//
//    Do not use this tool as a replacement for database tools that retrieve or modify actual student, book, booking, or fine records.
//    """
//            )
//    public String getRagPolicies(@ToolParam(description = "This is the query that is used to query the vector database") String query){
//        SearchRequest searchRequest= SearchRequest.builder()
//                .query(query)
//                .topK(5)
//                .similarityThreshold(0.5)
//                .build();
//
//        List<Document> doc = vectorStore.similaritySearch(searchRequest);
//
//        String ragContext = doc.stream()
//                .map(Document::getText)
//                .collect(Collectors.joining("\n\n"));
//
//        return ragContext;
//    }
//}
