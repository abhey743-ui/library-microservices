package com.MyLibraryServer.Dto;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BooksDto {

    private String bookName;

    private String bookBarCode;

    private String BookAuthor;

    private String BookTitle;

    private String bookDescription;

    private String bookType;

    private String BookCondition;
}
