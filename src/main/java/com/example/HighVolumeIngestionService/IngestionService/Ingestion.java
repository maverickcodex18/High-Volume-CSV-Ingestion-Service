package com.example.HighVolumeIngestionService.IngestionService;

import com.example.HighVolumeIngestionService.PostgresService.BatchInsertion;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;


/*

THIS CLASS ONLY HITS THE ENDPOINT /API/UPLOAD
THEN THE FILE GOES TO HTTPSERVLETREQUEST PARSER TO PARSE AND REMOVE FORM FIELDS, leaving only .csv contents  (parser.java)
THEN FILE GOES TO INPUTSTREAMING to read line by line without storing a single byte in local disk (InputStreaming.java)

*/

@RestController
@RequestMapping("/api")
public class Ingestion {

    private Parser parser;
    private BatchInsertion batchInsertion;

    //Constructor Injection
    public Ingestion(Parser parser, BatchInsertion batchInsertion){
        this.parser=parser;
        this.batchInsertion=batchInsertion;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadAPI(HttpServletRequest file){
        //IMPORTANT: # Disable MultipartFile class in applications.properties
        //ResponseEntity<fileDetails> -> returns RESPONSE BODY WITH JSON
        try {
            // Initialize a new session for this upload
            batchInsertion.initializeNewSession();
            
            //parse the input file (this starts async processing)
            parser.fileParser(file);

            // Wait for the table to be created (with 30 second timeout)
            String tableName = batchInsertion.getTableNameFuture()
                    .get(30, TimeUnit.SECONDS);
            
            return new ResponseEntity<>("File Uploaded Successfully. Please NOTE your Table Name : "+ tableName, HttpStatus.ACCEPTED);
        }
        catch (java.util.concurrent.TimeoutException e) {
            e.printStackTrace();
            return new ResponseEntity<>("Timeout: Table creation took too long", HttpStatus.REQUEST_TIMEOUT);
        }
        catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
}
