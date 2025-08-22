package com.hrushi.Telemetry.Analyser.collector.system;

import com.hrushi.Telemetry.Analyser.collector.Collector;
import com.hrushi.Telemetry.Analyser.collector.support.HostResolver;
import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import org.apache.kafka.common.utils.OperatingSystem;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;


@ConditionalOnProperty(prefix = "collector.system",name = "memoryEnabled",havingValue = "true",matchIfMissing = true)
public class MemoryCollector implements Collector {
    private final Collectorproperties props;
    private  final OperatingSystemMXBean osBean;
    private  final String host;
    public MemoryCollector(Collectorproperties props){
        this.props=props;
        this.osBean=(OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        this.host= HostResolver.resolve(props);
    }

    @Override public String name(){return  "system.memory";}

    @Override
    public Duration period() {
        return props.getSystem().getMemoryPeriod();
    }

    @Override
    public List<TelemetryPoint> collect() {
        long total=osBean.getTotalPhysicalMemorySize();
        long free=osBean.getFreePhysicalMemorySize();
        double usedPct=(total<=0) ? -1:(100.0 *(total-free)/total);
        return List.of(new TelemetryPoint(
                Instant.now(),
                "memory.utilization",
                usedPct,
                host,
                Map.of("host",host)
        ));


    }

}
