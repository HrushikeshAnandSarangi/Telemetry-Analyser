package com.hrushi.Telemetry.Analyser.collector;

import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(Collectorproperties.class)
public class CollectorConfig {}
