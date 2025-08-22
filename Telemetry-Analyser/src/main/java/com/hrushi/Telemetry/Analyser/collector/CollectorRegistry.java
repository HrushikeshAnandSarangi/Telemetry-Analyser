package com.hrushi.Telemetry.Analyser.collector;

import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class CollectorRegistry {
    private final List<Collector> collectors;
    public CollectorRegistry(List<Collector> collectors){
        this.collectors=collectors;
    }
    public List<TelemetryPoint>collectAll(){
        List<TelemetryPoint> out =new ArrayList<>();
        for (Collector c:collectors){
            try{
                out.addAll(c.collect());
            }catch (Exception ex){
                out.add(new TelemetryPoint(
                        Instant.now(),
                        "provider.status",
                        -1.0,
                        "collector",
                        java.util.Map.of("provider",c.name(),"error",ex.getClass().getSimpleName())
                ));
            }
        }
        return  out;
    }
}
