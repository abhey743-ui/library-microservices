package com.DataIngestion.Controller;
import com.DataIngestion.DataIngestion.AddingData;
//import com.DataIngestion.DataIngestion.FetchingData;
import com.DataIngestion.DataIngestion.ParentDocument;
import lombok.AllArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@AllArgsConstructor
public class TestController {
//    FetchingData fetchingData;
    AddingData addingData;
    @GetMapping("/get")
    public String  getDoc(){
        addingData.addCsvBookData();
        return "Added";

    }
//    @GetMapping("/getP")
//    public List<ParentDocument>getDocP(){
//        return this.fetchingData.getDoc();
//    }
//    public String addCsvBooks(){
//          addCsvBooks();
//          return "Added";
//
//
//    }
}
