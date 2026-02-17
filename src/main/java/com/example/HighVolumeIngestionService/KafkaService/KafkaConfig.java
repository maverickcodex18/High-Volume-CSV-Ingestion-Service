package com.example.HighVolumeIngestionService.KafkaService;

import com.example.HighVolumeIngestionService.PostgresService.BatchInsertion;
import lombok.Getter;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaConfig {

    private final BatchInsertion batchInsertion;
    private KafkaTemplate<String,String> template;

    //Constructor Injections
    public KafkaConfig(BatchInsertion batchInsertion, KafkaTemplate<String, String> template) {
        this.batchInsertion = batchInsertion;
        this.template = template;
    }

    @Bean
    public NewTopic topic() {
        /*
        CHECK WHETHER TOPIC EXISTS OR NOT
        IF NOT CREATES A NEW TOPIC
         */
        return TopicBuilder.name("topic1")
                .partitions(4)
                .replicas(1)
                .build();
    }

    //producer API

    public void SendToKafka(String str){
        try{
            template.send("topic1",str);
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }


    //consumer API
    @KafkaListener(id = "myId", topics = "topic1")
    public void listen(String line) {
        try{
            batchInsertion.insertToTable(line);
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
