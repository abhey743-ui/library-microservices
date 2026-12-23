package com.MyLibraryServer.MapStruct;
import com.MyLibraryServer.Dto.GetStudentBookingDto;
import com.MyLibraryServer.Entity.Booking;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Component
public class MappingsForBooking {

    public static  List<GetStudentBookingDto> convertBookingEntityToBookingDto(List<Booking> booking){
              List<GetStudentBookingDto> allBookings= new LinkedList<>();
              for(Booking b:booking){
                 GetStudentBookingDto bookingDto =   GetStudentBookingDto.builder()
                            .bookId(b.getBookId())
                            .bookingDateTime(b.getBookingDateTime())
                            .status(b.getStatus())
                            .studentId(b.getStudentId())
                         .returnedDateTime(b.getReturnedDateTime())
                            .build();
                 allBookings.add(bookingDto);
              }
              return allBookings;

    }


}
