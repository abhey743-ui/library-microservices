package com.MyLibraryServer.LibraryService;
import com.MyLibraryServer.Dto.AddBookDto;
import com.MyLibraryServer.Dto.BooksDto;
import com.MyLibraryServer.Dto.GetStudentBookingDto;
import com.MyLibraryServer.Dto.GetStudentsFineDto;
import com.MyLibraryServer.Entity.Booking;
import com.MyLibraryServer.Entity.Books;
import com.MyLibraryServer.Entity.StudentFines;
import com.MyLibraryServer.MapStruct.MapperForBooks;
import com.MyLibraryServer.MapStruct.MapperForStudentFine;
import com.MyLibraryServer.MapStruct.MappingsForBooking;
import com.MyLibraryServer.Repository.BookRepository;
import com.MyLibraryServer.Repository.BookingRepository;
import com.MyLibraryServer.Repository.StudentFinesRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import java.util.List;



@Service
@AllArgsConstructor
public class ServiceLayer {
       private BookRepository bookRepository;
       private StudentFinesRepository studentFinesRepository;
       private BookingRepository bookingRepository;

    @McpTool(
            name = "GetAllBooks",
            description = """
Retrieves all books in the library catalog.

Each record contains the book's name, barcode, author, title, description, type, and condition.

Use this tool when the user asks to list or browse the whole catalog, or when no specific book ID, title, or author is given.

This tool takes no input parameters.

For one book by its ID, use FindBookById instead.

If no books are found, say so clearly. Never invent book details.
"""
    )
       public List<BooksDto> getAllBooks(){
                List<Books>  allBooks =  bookRepository.findAll();
                return MapperForBooks.convertBookEntityToBookDto(allBooks);
       }
    @McpTool(
            name = "FindBookById",
            description = """
Retrieves one book from the catalog by its numeric book ID.

Returns the book's ID, name, title, author, type, condition, barcode, and description.

Use this tool when the user asks about a specific book and the book ID is known.

Required input: the numeric book ID. Use the ID from the user's request or the conversation context. Ask the user only if it cannot be determined.

To search by title or author, or to list the whole catalog, use the other book tools instead.

If no book is found, say so clearly. Never invent book details.
"""
    )
       public BooksDto getBook(@McpToolParam(description = "This is the book id used to fetch a particular book") Long bookId){
            return bookRepository.findBybookId(bookId);
       }



    @McpTool(
            name = "GetAllBookings",
            description = """
Retrieves all booking (borrowing) records across all students.

Each record contains the booking ID, book ID, student ID, booking date, return date, and status (BORROWED, RETURNED, or OVERDUE).

Use this tool when the user asks to list or view booking records for the whole library, not for one specific student.

This tool takes no input parameters.

For a single student's bookings, use GetStudentBookings instead.

It returns only booking data. It does not include book or student details such as titles or names.

If no records are found, say so clearly. Never invent booking information.
"""
    )
    public List<GetStudentBookingDto> getAllStudentBookings(){
            List<Booking> booking = bookingRepository.findAll();
         return   MappingsForBooking.convertBookingEntityToBookingDto(booking);
       }
    @McpTool(
            name = "GetAllFineInfo",
            description = """
Retrieves all fine records across all students.

Each record contains the fine ID, student ID, book ID, fine amount, reason, and payment status (PAID or UNPAID).

Use this tool when the user asks to list or view fine records for the whole library, not for one specific student.

This tool takes no input parameters.

For a single student's fines, use GetStudentFineInfo instead.

If no records are found, say so clearly. Never invent fine details.
"""
    )
       public List<GetStudentsFineDto> getALlStudentFineData(){
           List<StudentFines > studentFines = studentFinesRepository.findAll();
          return MapperForStudentFine.getFineEntityToFineDto(studentFines);
       }
    @McpTool(
            name = "GetStudentFineInfo",
            description = """
Retrieves the fine records of one student by their student ID.

Each record contains the fine ID, student ID, book ID, fine amount, reason, and payment status (PAID or UNPAID).

Use this tool when the user asks for a specific student's fines, unpaid fines, or payment status.

Required input: the student's ID. Use the ID from the user's request or the conversation context. Ask the user only if it cannot be determined.

This tool returns records for one student per call. For fines across all students, use GetAllFineInfo.

If no records are found, say so clearly. Never invent fine details.
"""
    )


       public List<GetStudentsFineDto> getStudentFine(@McpToolParam(description = "This is student id used to find fine information of a student ") Long studentId){

           List<StudentFines> studentFines = studentFinesRepository.findByStudentId(studentId);
           return MapperForStudentFine.getFineEntityToFineDto(studentFines);
       }
    @McpTool(
            name = "GetStudentBookings",
            description = """
Retrieves the booking (borrowing) records of one student by their numeric student ID.

Each record contains the booking date, return date, and status (BORROWED, RETURNED, or OVERDUE).

Use this tool when the user asks for a specific student's bookings, borrowed books, returned books, or overdue books.

Required input: the student's numeric ID. Use the ID from the user's request or the conversation context. Ask the user only if it cannot be determined.

This tool returns records for one student per call. For bookings across all students, use GetAllBookings.

If no records are found, say so clearly. Never invent booking information.
"""
    )

    public List<GetStudentBookingDto> getAStudentBookings(@McpToolParam(description = "This is student id") Long studentId){
           List<Booking> allBookings =  bookingRepository.findByStudentId(studentId);
           return MappingsForBooking.convertBookingEntityToBookingDto(allBookings);

       }

    @Transactional
    @McpTool(
            name = "AddBook",
            description = """
Creates a new book in the library catalog.

All fields are required:
- bookName: short book name
- bookTitle: full book title
- bookAuthor: author's full name
- bookType: book category
- bookCondition: NEW, GOOD, or FAIR
- bookBarCode: unique barcode
- bookDescription: description of the book

Collect any missing fields from the user, one or several at a time. Never invent values.
Before calling, show the details to the user and get their confirmation.
Report success only if the tool result confirms it; if it fails, report the error.

Use only for creating new books, not for searching, updating, or deleting.
"""
    )
    public AddBookDto addBook(AddBookDto addBookDto) {
        Books books = MapperForBooks.bookDtoToBookEntity(addBookDto);
        Books savedBook = bookRepository.save(books);
        return addBookDto;
    }

}
