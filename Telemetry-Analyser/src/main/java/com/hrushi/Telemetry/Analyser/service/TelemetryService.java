package com.hrushi.Telemetry.Analyser.service;


import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.hrushi.Telemetry.Analyser.repository.TelemetryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TelemetryService {
    private  final TelemetryRepository telemetryRepository;
    public  TelemetryService(TelemetryRepository telemetryRepository){
        this.telemetryRepository=telemetryRepository;
    }
    public TelemetryData saveTelemetry(String metricType,Double metricValue,String hostname){
        TelemetryData data= new TelemetryData(
                LocalDateTime.now(),
                metricType,
                metricValue,
                hostname
        );
        return  telemetryRepository.save(data);
    }
    public List<TelemetryData> getRecentTelemetry(String metricType, int limit){
        return telemetryRepository.findTop10ByMetricTypeOrderByTimestampDesc(metricType);

    }
    public  void saveAll(List<TelemetryPoint> points){

    }
}
