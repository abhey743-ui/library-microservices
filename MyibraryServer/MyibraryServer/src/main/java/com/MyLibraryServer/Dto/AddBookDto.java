package com.MyLibraryServer.Dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.ai.mcp.annotation.McpToolParam;

@Data
public class AddBookDto {
    @NotBlank(message = "Book name cannot be blank")
    @McpToolParam(description = "This is book name which is required")
    private String bookName;
    @NotBlank(message = "Bar code cannot be blank")
    @McpToolParam(description = "This is bookBarCode which is required")
    private String bookBarCode;
    @McpToolParam(description = "This is BookAuthor which is required")
    @NotBlank(message = "BookAuthor cannot be blank")
    private String BookAuthor;
    @McpToolParam(description = "This is book title which is required")
    @NotBlank(message = "Book Title cannot be blank")
    private String BookTitle;
    @McpToolParam(description = "This is book description which is required")
    @NotBlank(message = "Book description cannot be blank ")
    private String bookDescription;
    @McpToolParam(description = "This is book Type which is required")
    @NotBlank(message = "Book type cannot be blank ")
    private String bookType;
    @McpToolParam(description = "This is book condition which is required")
    @NotBlank(message = "Book condition cannot be blank ")
    private String BookCondition;
}
