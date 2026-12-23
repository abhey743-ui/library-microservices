package com.MyLibrary.Library.RagPipeline.MongoDB;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParentDocumentRepository
        extends MongoRepository<ParentDocument, String> {
}
