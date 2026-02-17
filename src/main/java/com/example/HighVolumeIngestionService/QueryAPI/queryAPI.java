package com.example.HighVolumeIngestionService.QueryAPI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class queryAPI {
    private final JdbcTemplate jdbcTemplate;


    //constructor injection
    public queryAPI(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @PostMapping("/query")
    public ResponseEntity<List<Map<String,Object>>> query(@RequestBody String sql){
        try{
            /*
            generates for each row
            map with key as column name and value as column value
             */
            List<Map<String,Object>> response=jdbcTemplate.queryForList(sql);
            return new ResponseEntity<>(response,HttpStatus.ACCEPTED);

            //automatically converts List to JSON
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(List.of(Map.of("error", e.getMessage())),
                    HttpStatus.BAD_REQUEST);
        }
    }
}
