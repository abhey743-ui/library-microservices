//package com.DataIngestion.DataIngestion;
//
//import org.springframework.ai.document.Document;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class FetchingData {
//    ParentDocumentRepository parentDocumentRepository;
//    VectorStore vectorStore;
//    FetchingData(VectorStore vectorStore,ParentDocumentRepository parentDocumentRepository){
//         this.parentDocumentRepository=parentDocumentRepository;
//         this.vectorStore=vectorStore;
//
//    }
//    public List<ParentDocument> getDoc(){
//         return    parentDocumentRepository.findAll();
//    }
//
//}
