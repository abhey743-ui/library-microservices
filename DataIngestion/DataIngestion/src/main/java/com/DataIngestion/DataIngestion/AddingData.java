
package com.DataIngestion.DataIngestion;

import ai.docling.serve.api.DoclingServeApi;
import ai.docling.serve.api.chunk.request.options.HybridChunkerOptions;
import ai.docling.serve.api.convert.request.options.ConvertDocumentOptions;
import ai.docling.serve.api.convert.request.options.HeadingHierarchyOptions;

import io.arconia.ai.document.docling.DoclingDocumentReader;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.tika.parser.csv.TextAndCSVParser;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.stringtemplate.v4.ST;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AddingData {

    private final VectorStore store;
    private final VectorStore csvV;
    private final DoclingServeApi docling;
    private final ParentDocumentRepository parents;
    private final Resource pdf;
    private final Resource csvFile;

    AddingData(
            @Qualifier("openSearchVectorStoreCsv") VectorStore vectorStore,

            @Value("classpath:document/LibCsv.csv")
            Resource resource,
            @Value("classpath:document/lib.pdf") Resource pdf,
            DoclingServeApi docling,
            @Qualifier("openSearchVectorStore") VectorStore store,
            ParentDocumentRepository parents) {
        this.csvFile=resource;
        this.pdf = pdf;
        this.docling = docling;
        this.store = store;
        this.parents = parents;
        this.csvV=vectorStore;
    }

    public void loadData() {

        log.info("Entered the load logic");

        parents.deleteAll();

        if (parents.count() > 0) {
            log.info("Parent documents already exist. Skipping ingestion.");
            return;
        }
        List<Document> childChunks = DoclingDocumentReader.builder()
                .doclingServeApi(docling)
                .convertOptions(ConvertDocumentOptions.builder()
                        .abortOnError(true)
                        .doTableStructure(true)
                        .headingHierarchyOptions(
                                HeadingHierarchyOptions.builder().build()
                        )
                        .build())
                .chunkerOptions(HybridChunkerOptions.builder()
                        .maxTokens(500)
                        .useMarkdownTables(true)
                        .mergePeers(true)
                        .build())
                .files(pdf)
                .build()
                .get();
         List<String>  allHeadings = (List<String>) childChunks.get(0).getMetadata().get("headings");
         String heading = null;
         List<Document> parentDocs=  new ArrayList<>();
         List<Document>childDocs= new ArrayList<>();

        for(Document d: childChunks){
               List<String > headings= (List<String>) d.getMetadata().get("headings");
               String childHeading = headings.get(0);
               if(heading == null){
                        heading= childHeading;
                        String id = UUID.randomUUID().toString();
                        Map<String,Object>  mData = d.getMetadata();
                        mData.put("parent_id",id);

                       Document parent = new Document(id,d.getText(),d.getMetadata());

                       Document child = new Document(d.getId(),d.getText(),mData);
                       childDocs.add(child);
                       parentDocs.add(parent);
                       continue;
               }else{
                      if(childHeading.equals(heading)){
                            String pText =  parentDocs.getLast().getText();
                            pText=pText+"\n\n"+d.getText();
                            Document pd=  parentDocs.getLast();
                            Document newP= new Document(pd.getId(),pText,pd.getMetadata());
                            parentDocs.removeLast();
                            parentDocs.add(newP);
                            Map<String,Object> meta = d.getMetadata();
                            meta.put("parent_id", pd.getId());
                            Document child = new Document(d.getId(),d.getText(),meta);
                            childDocs.add(child);
                      }else{
                             String id = UUID.randomUUID().toString();
                             Map<String,Object>  mData = d.getMetadata();
                             mData.put("parent_id",id);
                             Document parent= new Document(id,d.getText(),d.getMetadata());
                             Document child= new Document(d.getId(),d.getText(),mData);
                            parentDocs.add(parent);
                            childDocs.add(child);
                            heading=childHeading;
                      }
               }


        }
       List<ParentDocument>  parentDocuments = parentDocs.stream().map(m->{
               ParentDocument parentDocument = new ParentDocument();
               parentDocument.setContent(m.getText());
               parentDocument.setMetadata(m.getMetadata());
               parentDocument.setId(m.getId());
               return parentDocument;
        }).toList();
        store.add(childDocs);
        parents.saveAll(parentDocuments);
        log.info("The parent doc {}",parentDocuments);
        log.info("The child doc {} ",childDocs);

    }
    @SneakyThrows
    public void addCsvBookData() {
        List<Document> documentList = new ArrayList<>();
        Set<String> contentColumns = Set.of(
                "title", "subtitle", "author", "additional_contributors",
                "category", "subcategory", "subject_headings", "keywords",
                "series", "description", "chapter_outline", "related_subjects", "search_text"
        );

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        try (Reader reader = new BufferedReader(new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = csvFormat.parse(reader)) {

            for (CSVRecord record : parser) {
                Map<String, Object> metadata = new HashMap<>();
                record.toMap().forEach((key, value) -> {
                    if (value != null && !value.isBlank()) {
                        metadata.put(key.trim(), value.trim());
                    }
                });
                String content = record.toMap().entrySet().stream()
                        .filter(entry -> contentColumns.contains(entry.getKey().trim()))
                        .filter(entry -> entry.getValue() != null && !entry.getValue().isBlank())
                        .map(entry -> entry.getKey().trim() + ": " + entry.getValue().trim())
                        .collect(Collectors.joining("\n"));
                String docId = record.isMapped("catalogue_record_id") && !record.get("catalogue_record_id").isBlank()
                        ? record.get("catalogue_record_id").trim()
                        : UUID.randomUUID().toString();

                Document doc = Document.builder()
                        .id(docId)
                        .text(content)
                        .metadata(metadata)
                        .build();

                documentList.add(doc);
            }

        }

        for(Document i:documentList){
            System.out.println(i.getText());
            System.out.println(i.getMetadata());
            System.out.println("****************   NEXT DOC *****************");
        }

        csvV.add(documentList);

    }

}
