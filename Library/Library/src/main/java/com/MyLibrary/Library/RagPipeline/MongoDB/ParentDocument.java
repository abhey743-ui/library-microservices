
package com.MyLibrary.Library.RagPipeline.MongoDB;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.stereotype.Component;


import java.util.Map;

@Document(collection = "parent_documents")
public class ParentDocument {
    private String id;

    private String content;

    private Map<String, Object> metadata;

    public ParentDocument() {
    }

    public ParentDocument(String content, Map<String, Object> metadata) {
        this.content = content;
        this.metadata = metadata;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
