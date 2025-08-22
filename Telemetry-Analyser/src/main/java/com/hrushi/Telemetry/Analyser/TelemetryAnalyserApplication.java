package com.hrushi.Telemetry.Analyser;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TelemetryAnalyserApplication {

	public static void main(String[] args) {
		SpringApplication.run(TelemetryAnalyserApplication.class, args);
	}

}
