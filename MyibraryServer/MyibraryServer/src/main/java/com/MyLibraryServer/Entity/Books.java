package com.MyLibraryServer.Entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@Entity
@Table(name = "Books")
@Getter
@Setter
public class Books {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long BookId;
    private String bookName;
    private String bookBarCode;
    private String BookAuthor;
    private String BookTitle;
    private String bookDescription;
    private String bookType;
    private String BookCondition;

}
