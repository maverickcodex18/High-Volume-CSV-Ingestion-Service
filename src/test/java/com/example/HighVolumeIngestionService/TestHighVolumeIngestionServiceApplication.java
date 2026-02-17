package com.example.HighVolumeIngestionService;

import org.springframework.boot.SpringApplication;

public class TestHighVolumeIngestionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(HighVolumeIngestionServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
