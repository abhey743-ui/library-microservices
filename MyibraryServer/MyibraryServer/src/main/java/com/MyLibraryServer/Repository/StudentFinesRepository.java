package com.MyLibraryServer.Repository;
import com.MyLibraryServer.Entity.StudentFines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface StudentFinesRepository extends JpaRepository<StudentFines,Long> {
    @Query("select s from StudentFines s")
    List<StudentFines> findByStudentId(Long studentId);

}
