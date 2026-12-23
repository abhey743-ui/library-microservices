package com.MyLibraryServer.Entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;


@Entity
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;
    private Long studentId;
    private Long bookId;
    private LocalDateTime bookingDateTime;
    private String status;
    private LocalDateTime returnedDateTime;


}
