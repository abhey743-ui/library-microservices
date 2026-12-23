package com.MyLibraryServer.MapStruct;

import com.MyLibraryServer.Dto.GetStudentsFineDto;
import com.MyLibraryServer.Entity.StudentFines;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MapperForStudentFine {
    public static  List<GetStudentsFineDto> getFineEntityToFineDto(List<StudentFines > studentFines){
           List<GetStudentsFineDto> allFineInfo= new ArrayList<>();
           for(StudentFines s: studentFines){
             GetStudentsFineDto allFineDto =  GetStudentsFineDto.builder()
                          .fine(s.getFine())
                          .reason(s.getReason())
                          .bookId(s.getBookId())
                          .status(s.getStatus())
                           .studentId(s.getStudentId())
                          .build();
                  allFineInfo.add(allFineDto);
           }
           return allFineInfo;

    }
}
