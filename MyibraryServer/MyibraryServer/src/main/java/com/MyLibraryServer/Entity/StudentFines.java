package com.MyLibraryServer.Entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
public class StudentFines {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;
    private Long studentId;
    private Long bookId;
    private String reason;
    private Double fine;
    private String status;
}
