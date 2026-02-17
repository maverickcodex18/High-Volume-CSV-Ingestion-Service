package com.example.HighVolumeIngestionService.IngestionService;

import com.example.HighVolumeIngestionService.KafkaService.KafkaConfig;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class InputStreaming {

    private KafkaConfig kafkaWriter;

    //construction injection
    public InputStreaming(KafkaConfig kafkaWriter){
        this.kafkaWriter=kafkaWriter;
    }

    // CHANGED: Now accepts generic InputStream
    public void inputStreaming(InputStream inputStream) {
        System.out.println("Starting high-volume ingestion");

        // try-with-resources closes the stream automatically when done
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            // InputStream reads data in RAW Binary format
            //BufferedReader is BEST Reader to read files and wrap binary data into Strings/Readable format
            String line;
            long noOfLines = 0;

            while ((line = reader.readLine()) != null) {
                noOfLines++;
                // Send to KafkaConfig
                kafkaWriter.SendToKafka(line);
                // Log progress every 100k lines to avoid disk/console spam
                if (noOfLines % 100000 == 0) {
                    System.out.println("Streamed: " + noOfLines + " rows...");
                }
            }
            System.out.println("Completed: " + noOfLines + " rows processed.");


        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Stream broke: " + e.getMessage(), e);
        }
    }
}