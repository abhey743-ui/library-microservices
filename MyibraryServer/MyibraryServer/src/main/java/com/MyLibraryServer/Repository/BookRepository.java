package com.MyLibraryServer.Repository;

import com.MyLibraryServer.Dto.BooksDto;
import com.MyLibraryServer.Entity.Books;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Books,Long > {
    BooksDto findBybookId(Long bookId);

}
