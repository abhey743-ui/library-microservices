package com.MyLibraryServer.MapStruct;

import com.MyLibraryServer.Dto.AddBookDto;
import com.MyLibraryServer.Dto.BooksDto;
import com.MyLibraryServer.Entity.Books;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MapperForBooks {
     public static List<BooksDto> convertBookEntityToBookDto(List<Books>allBooks){
          List<BooksDto> allBooksDto= new ArrayList<>();
         for(Books b : allBooks){
                BooksDto booksDto = BooksDto
                        .builder().BookAuthor(b.getBookAuthor())
                        .BookCondition(b.getBookCondition())
                        .bookDescription(b.getBookDescription())
                        .BookTitle(b.getBookTitle())
                        .bookType(b.getBookType())
                        .bookBarCode(b.getBookBarCode())
                        .bookName(b.getBookName())
                        .build();
                allBooksDto.add(booksDto);
         }
         return allBooksDto;
     }

     public static Books bookDtoToBookEntity(AddBookDto booksDto){
            Books books = new Books();
            books.setBookAuthor(booksDto.getBookAuthor());
            books.setBookCondition(booksDto.getBookCondition());
            books.setBookDescription(booksDto.getBookDescription());
            books.setBookName(booksDto.getBookName());
            books.setBookTitle(booksDto.getBookTitle());
            books.setBookType(booksDto.getBookType());
            books.setBookBarCode(booksDto.getBookBarCode());
            return books;
     }
}
