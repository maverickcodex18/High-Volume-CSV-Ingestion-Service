package com.example.HighVolumeIngestionService.PostgresService;

import lombok.Getter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
public class BatchInsertion {
    private final JdbcTemplate jdbctemplate;
    private boolean isTableCreated=false;
    private String tableName;
    private long noOfColumns;
    private String cleanColumns;
    private String placeholdersForInsertQuery;
    
    // Future that will be completed when table is created
    private CompletableFuture<String> tableNameFuture;

    //constructor injection
    public BatchInsertion(JdbcTemplate jdbctemplate) {
        this.jdbctemplate = jdbctemplate;
        this.tableNameFuture = new CompletableFuture<>();
    }
    
    /**
     * Initialize a new future for a new upload session.
     * Call this before starting a new file upload.
     */
    public void initializeNewSession() {
        this.tableNameFuture = new CompletableFuture<>();
        this.isTableCreated = false;
    }
    
    /**
     * Get the future that will be completed when table is created.
     * @return CompletableFuture that resolves to the table name
     */
    public CompletableFuture<String> getTableNameFuture() {
        return this.tableNameFuture;
    }

    private void generateDynamicTableName(){
        try{
            String query="CREATE SEQUENCE IF NOT EXISTS dynamicTables START WITH 1";
            jdbctemplate.execute(query);
            long nextTableNo=jdbctemplate.queryForObject("SELECT nextval('dynamicTables')", Long.class);
            this.tableName="Table_"+nextTableNo;
        }
        catch (Exception e){
            System.err.println("Failed to Generate Dynamic Table Name..........");
            e.printStackTrace();
        }
    }
    private void createDynamicDatabaseSchema(String line){
        try{
            String[] headers=line.split(",");
            this.noOfColumns=headers.length;
            // 1. Sanitize and force valid identifiers
            this.cleanColumns = Arrays.stream(headers)
                    .map(h -> {
                        String clean = h.trim().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
                        // If it starts with a digit, prefix it with 'col_'
                        if (Character.isDigit(clean.charAt(0))) {
                            clean = "col_" + clean;
                        }
                        return clean;
                    })
                    .collect(Collectors.joining(", "));
            String[] cleancolumnsList=this.cleanColumns.split(",");

            //generate table name
            generateDynamicTableName();

            //query to create a table schema
            String query="CREATE TABLE IF NOT EXISTS "+this.tableName+" ( ";
            for(int i=0;i<this.noOfColumns;i++){
                query+=cleancolumnsList[i]+" TEXT ";
                if(i<this.noOfColumns-1) query+=", ";
            }
            query+=");";

            //executing
            jdbctemplate.execute(query);
            this.isTableCreated=true;
            
            // Complete the future with the table name
            this.tableNameFuture.complete(this.tableName);

            //creating placeholders for insert query
            // Prepare the INSERT template using '?' placeholders
            this.placeholdersForInsertQuery=Arrays.stream(headers).map(h -> "?").collect(Collectors.joining(", "));
        }
        catch (Exception e){
            System.err.println("Failed to Create Dynamic Database.......");
            e.printStackTrace();
        }

    }

    private void insertData(String line){
        try{

            // This regex splits on commas that are followed by an even number of quotes
            // (meaning the comma is outside a quoted string)
            String[] content = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1); //-1 is to keep trailing spaces

            //validating correct row
            //no of columns<= no of Header Columns
            if(content.length>this.noOfColumns){
                System.out.println("Dirty Row found ............................");
                System.out.println(line);
                return;
            }

            String query="INSERT INTO "+this.tableName+" ("+this.cleanColumns+" ) VALUES ("+this.placeholdersForInsertQuery+");";
            //inserting
            jdbctemplate.update(query,(Object[]) content);
        }
        catch (Exception e){
            System.err.println("Failed to Insert Row...........");
            e.printStackTrace();
        }

    }

    public void insertToTable(String line){
        //return table name
        try{
            if(!isTableCreated) createDynamicDatabaseSchema(line);
            else insertData(line);
        }
        catch (Exception e){
            System.err.println("Failed to Insert into Table............");
            e.printStackTrace();
        }
    }

}
